package Engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import Game.Board;
import Game.Color;
import Game.Game;
import Game.GameStatus;
import Game.Move;
import Game.PieceType;

public class Search {
    static final int MATE_SCORE = 100_000;
    static final int MATE_THRESHOLD = 90_000;
    private static final int REVERSE_FUTILITY_MARGIN = 150;
    private static final int FUTILITY_MARGIN = 150;
    private static final int ASPIRATION_START_DEPTH = 5;
    private static final int ASPIRATION_MARGIN = 50;


    private final Map<Long, TranspositionEntry> transpositionTable = new HashMap<>();
    private final int[][][] history = new int[2][64][64]; // [color][from][to]
    private final Move[][] killerMoves = new Move[64][2]; // [ply]
    private boolean timedSearch = false;
    private long deadlineNanos;
    private long nodes;

    record IterationInfo(int depth, int score, long nodes, long elapsedNanos) {}

    private static final class SearchTimeout extends RuntimeException {
        SearchTimeout() {
            super(null, null, false, false);
        }
    }

    private void checkTime() {
        if (timedSearch && System.nanoTime() - deadlineNanos > 0) {
            throw new SearchTimeout();
        }
    }

    private ScoredMove minimax(Game game, int depth, int alpha, int beta, boolean maximizingPlayer, Move preferredMove, boolean root, int ply, boolean allowNullMove) {
        checkTime();
        nodes++;

        if (depth < 1) {
            //return new ScoredMove(null, Evaluator.evaluate(game.getBoardSnapshot()));
            return new ScoredMove(null, quiescence(game, alpha, beta, 0)); // Quiescence search
        }

        long key = game.positionKey();
        TranspositionEntry entry = transpositionTable.get(key);
        if (entry != null && entry.depth() >= depth && Math.abs((long) entry.score()) < MATE_THRESHOLD) {
            int score = entry.score();

            boolean canReturn = switch (entry.bound()) {
                case EXACT -> true;
                case LOWER_BOUND -> score >= beta;
                case UPPER_BOUND -> score <= alpha;
            };

            if (canReturn) {
                return new ScoredMove(entry.bestMove(), score);
            }
        }
        if (preferredMove == null && entry != null) {
            preferredMove = entry.bestMove();
        }
        int originalAlpha = alpha;
        int originalBeta = beta;

        Move firstKiller = ply < killerMoves.length ? killerMoves[ply][0] : null;
        Move secondKiller = ply < killerMoves.length ? killerMoves[ply][1] : null;
        Board board = game.getBoardSnapshot();
        List<ScoredMove> legalMoves = orderedMoves(game, board, false, true, firstKiller, secondKiller);
        if (legalMoves.isEmpty()) {
            int score = 0;
            if (game.isSideToMoveInCheck()) {
                score = maximizingPlayer ? -MATE_SCORE - depth : MATE_SCORE + depth;
            }
            return new ScoredMove(null, score);
        }

        boolean pruneLateQuietMoves = false;
        if (!root && depth <= 2
                && (long) beta - alpha == 1
                && alpha > -MATE_THRESHOLD && beta < MATE_THRESHOLD
                && !game.isSideToMoveInCheck()) {
            int margin = REVERSE_FUTILITY_MARGIN * depth;
            int staticScore = Evaluator.evaluate(board);

            boolean canCutOff = maximizingPlayer ? staticScore - margin >= beta : staticScore + margin <= alpha;
            if (canCutOff) {
                return new ScoredMove(null, maximizingPlayer ? beta : alpha);
            }
            int futilityMargin = FUTILITY_MARGIN * depth;
            pruneLateQuietMoves = maximizingPlayer
                ? staticScore + futilityMargin <= alpha
                : staticScore - futilityMargin >= beta;
        }

        if (allowNullMove && !root && depth >= 4
                && (long) beta - alpha == 1
                && alpha > -MATE_THRESHOLD && beta < MATE_THRESHOLD
                && !game.isSideToMoveInCheck()
                && canCutOffWithNullMove(game, board, depth, alpha, beta, maximizingPlayer, ply)) {
            return new ScoredMove(null, maximizingPlayer ? beta : alpha);
        }

        ScoredMove bestMove = null;

        if (preferredMove != null) { // move from previous depth as preferred move
            // Prioritize the preferred move if it's legal
            for (int i = 0; i < legalMoves.size(); i++) {
                if (preferredMove.equals(legalMoves.get(i).getMove())) {
                    ScoredMove preferred = legalMoves.remove(i);
                    legalMoves.add(0, preferred);
                    break;
                }
            }
        }

        boolean canReduce = !root && depth >= 4 && !game.isSideToMoveInCheck();
        int moveIndex = 0;

        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (ScoredMove candidate : legalMoves) {
                Move move = candidate.getMove();
                int reduction = canReduce && candidate.isQuiet() ? lateMoveReduction(depth, moveIndex) : 0;
                boolean skipQuiet = pruneLateQuietMoves && moveIndex >= 4 && candidate.isQuiet();
                int score = searchPvsChild(game, move, depth, alpha, beta, true, reduction, moveIndex == 0, ply, skipQuiet);
                moveIndex++;

                if (score > maxEval) {
                    maxEval = score;
                    bestMove = new ScoredMove(move, maxEval);
                }
                alpha = Math.max(alpha, score);
                if (beta <= alpha) {
                    if (candidate.isQuiet()) {
                        int side = maximizingPlayer ? 0 : 1;
                        remeberKiller(ply, move);
                        history[side][move.from()][move.to()] += depth * depth;
                    }
                    break; // Beta cut-off
                }
            }
        } else {
            int minEval = Integer.MAX_VALUE;
            for (ScoredMove candidate : legalMoves) {
                Move move = candidate.getMove();
                int reduction = canReduce && candidate.isQuiet() ? lateMoveReduction(depth, moveIndex) : 0;
                boolean skipQuiet = pruneLateQuietMoves && moveIndex >= 4 && candidate.isQuiet();
                int score = searchPvsChild(game, move, depth, alpha, beta, false, reduction, moveIndex == 0, ply, skipQuiet);
                moveIndex++;

                if (score < minEval) {
                    minEval = score;
                    bestMove = new ScoredMove(move, minEval);
                }
                beta = Math.min(beta, score);
                if (beta <= alpha) {
                    if (candidate.isQuiet()) {
                        int side = maximizingPlayer ? 0 : 1;
                        remeberKiller(ply, move);
                        history[side][move.from()][move.to()] += depth * depth;
                    }
                    break; // Alpha cut-off
                }
            }
        }

        if (bestMove != null && (entry == null || depth >= entry.depth())) {
            int score = bestMove.getScore();
            BoundType bound;

            if (score <= originalAlpha) {
                bound = BoundType.UPPER_BOUND;
            } else if (score >= originalBeta) {
                bound = BoundType.LOWER_BOUND;
            } else {
                bound = BoundType.EXACT;
            }

            transpositionTable.put(key, new TranspositionEntry(depth, score, bestMove.getMove(), bound));
        }
        return bestMove;
    }

    private boolean canCutOffWithNullMove(Game game, Board board, int depth, int alpha,
                                          int beta, boolean maximizingPlayer, int ply) {
        Color side = game.nextMovingColor();
        long nonPawnMaterial = board.getPieces(side, PieceType.KNIGHT)
            | board.getPieces(side, PieceType.BISHOP)
            | board.getPieces(side, PieceType.ROOK)
            | board.getPieces(side, PieceType.QUEEN);
        if (nonPawnMaterial == 0) {
            return false;
        }

        int staticScore = Evaluator.evaluate(board);
        if (maximizingPlayer ? staticScore < beta : staticScore > alpha) {
            return false;
        }

        Game.NullMoveState previous = game.makeNullMove();
        try {
            if (game.getGameStatus() != GameStatus.ONGOING) {
                return false;
            }
            // The window is already one point wide. Spend one ply on the pass
            // and reduce the remaining search by another two plies.
            int score = minimax(game, depth - 3, alpha, beta, !maximizingPlayer,
                null, false, ply + 1, false).getScore();
            return Math.abs((long) score) < MATE_THRESHOLD
                && (maximizingPlayer ? score >= beta : score <= alpha);
        } finally {
            game.undoNullMove(previous);
        }
    }

    private static int lateMoveReduction(int depth, int moveIndex) {
        if (moveIndex < 4) return 0;
        return depth >= 7 && moveIndex >= 8 ? 2 : 1;
    }

    private int searchPvsChild(Game game, Move move, int depth, int alpha, int beta, boolean maximizingPlayer, int reduction, boolean firstMove, int ply, boolean skipQuiet) {
        int probeAlpha = firstMove || maximizingPlayer ? alpha : beta - 1;
        int probeBeta = firstMove || !maximizingPlayer ? beta : alpha + 1;

        game.makeMoveUnchecked(move, depth == 1 || skipQuiet);
        try {
            if (skipQuiet && game.getGameStatus() == GameStatus.ONGOING) {
                // Keep the score and move from the children already searched.
                return maximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
            }
            if (reduction > 0 && !game.isSideToMoveInCheck()) {
                int reducedDepth = depth - 1 - reduction;
                int trialScore = minimax(game, reducedDepth, probeAlpha, probeBeta, !maximizingPlayer, null, false, ply + 1, true).getScore();
                if (maximizingPlayer ? trialScore <= probeAlpha : trialScore >= probeBeta) {
                    return trialScore;
                }
           }

            int score = minimax(game, depth - 1, probeAlpha, probeBeta, !maximizingPlayer, null, false, ply + 1, true).getScore();
            if (!firstMove && score > alpha && score < beta) {
                return minimax(game, depth - 1, alpha, beta, !maximizingPlayer, null, false, ply + 1, true).getScore();
            }
            return score;
        } finally {
            game.undoLastMove();
        }
    }

    private int quiescence(Game game, int alpha, int beta, int ply) {
        checkTime();
        if (ply > 0) {
            nodes++; // Minimax already counted the position at ply zero.
        }

        GameStatus status = game.getGameStatus();
        boolean maximizing = game.nextMovingColor() == Color.WHITE;

        if (status == GameStatus.CHECKMATE) {
            return maximizing ? -MATE_SCORE + ply : MATE_SCORE - ply;
        }
        if (status == GameStatus.STALEMATE || status == GameStatus.DRAW) {
            return 0;
        }

        boolean inCheck = status == GameStatus.CHECK;
        var board = game.getBoardSnapshot();
        // Bound the search even if checking evasions repeat.
        final int maxQuiescencePly = 32;
        if (ply == maxQuiescencePly) {
            return Evaluator.evaluate(board);
        }

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        if (!inCheck) {
            bestScore = Evaluator.evaluate(board);
            if (maximizing) {
                alpha = Math.max(alpha, bestScore);
            } else {
                beta = Math.min(beta, bestScore);
            }
            if (alpha >= beta) {
                return bestScore;
            }
        }

        for (ScoredMove candidate : orderedMoves(game, board, !inCheck, false, null, null)) {
            Move move = candidate.getMove();
            game.makeMoveUnchecked(move);
            int score;
            try {
                score = quiescence(game, alpha, beta, ply + 1);
            } finally {
                game.undoLastMove();
            }

            if (maximizing) {
                bestScore = Math.max(bestScore, score);
                alpha = Math.max(alpha, bestScore);
            } else {
                bestScore = Math.min(bestScore, score);
                beta = Math.min(beta, bestScore);
            }
            if (alpha >= beta) {
                break;
            }
        }
        return bestScore;
    }

    private List<ScoredMove> orderedMoves(Game game, Board board, boolean tacticalOnly, boolean useHistory, Move firstKiller, Move secondKiller) {
        List<Move> legalMoves = tacticalOnly ? game.getAllTacticalLegalMoves() : game.getAllLegalMoves();
        List<ScoredMove> ordered = new ArrayList<>(legalMoves.size());
        for (Move move : legalMoves) {
            PieceType attacker = board.getPieceType(move.from());
            PieceType victim = board.getPieceType(move.to());
            if (victim == null && attacker == PieceType.PAWN && move.from() % 8 != move.to() % 8) {
                victim = PieceType.PAWN; // En passant lands on an empty square.
            }

            int priority = 0;
            if (victim != null) {
                int exchange = StaticExchange.evaluate(board, move, game.nextMovingColor(), attacker, victim);
                int capturePriority = 8 * orderingValue(victim) - orderingValue(attacker);
                priority = exchange * 64 + capturePriority;
            }
            if (move.promotion() != null) {
                priority += 100 + orderingValue(move.promotion());
            }
            boolean quiet = victim == null && move.promotion() == null;
            if (quiet && useHistory) {
                int side = game.nextMovingColor() == Color.WHITE ? 0 : 1;
                priority = history[side][move.from()][move.to()];
            }

            ordered.add(new ScoredMove(move, priority, quiet));
        }
        ordered.sort(Comparator.comparing(ScoredMove::isQuiet)
            .thenComparing(candidate ->
                    !(candidate.isQuiet() && candidate.getMove().equals(firstKiller)))
            .thenComparing(candidate ->
                    !(candidate.isQuiet() && candidate.getMove().equals(secondKiller)))
            .thenComparing(Comparator.comparingInt(ScoredMove::getScore).reversed()));
        return ordered;
    }

    private int orderingValue(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 2;
            case ROOK -> 3;
            case QUEEN -> 4;
            case KING -> 5;
        };
    }

    private void remeberKiller(int ply, Move move) {
        if (ply >= killerMoves.length || move.equals(killerMoves[ply][0]))  return;

        killerMoves[ply][1] = killerMoves[ply][0];
        killerMoves[ply][0] = move;
    }

    public Move findBestMove(Game game, int depth) {
        return findBestMove(game, depth, 0);
    }

    public Move findBestMove(Game game, int depth, long moveTimeMs) {
        return findBestMove(game, depth, moveTimeMs, null);
    }

    Move findBestMove(Game game, int depth, long moveTimeMs, Consumer<IterationInfo> reportProgress) {
        long startNanos = System.nanoTime();
        timedSearch = moveTimeMs > 0;
        deadlineNanos = startNanos + java.util.concurrent.TimeUnit.MILLISECONDS.toNanos(moveTimeMs);
        nodes = 0;

        // cleaning all tables ----
        transpositionTable.clear();
        for (int[][] sideHistory : history) {
            for (int[] fromHistory : sideHistory) {
                java.util.Arrays.fill(fromHistory, 0);
            }
        }

        List<Move> legalMoves = game.getAllLegalMoves();
        for (Move[] killerAtPly : killerMoves) {
            java.util.Arrays.fill(killerAtPly, null);
        }
        // -------------------------

        boolean maximizingPlayer = game.nextMovingColor() == Color.WHITE;
        Move bestMove = legalMoves.get(0); // Fallback if depth 1 runs out of time .
        Move preferredMove = null;
        int previousScore = 0;

        try {
            for (int currentDepth = 1; currentDepth <= depth; currentDepth++) {
                boolean useAspiration = currentDepth >= ASPIRATION_START_DEPTH
                    && Math.abs(previousScore) < MATE_THRESHOLD - ASPIRATION_MARGIN;
                int alpha = useAspiration ? previousScore - ASPIRATION_MARGIN : Integer.MIN_VALUE;
                int beta = useAspiration ? previousScore + ASPIRATION_MARGIN : Integer.MAX_VALUE;
                ScoredMove result = minimax(game, currentDepth, alpha, beta,
                    maximizingPlayer, preferredMove, true, 0, true);
                if (useAspiration && (result.getScore() <= alpha || result.getScore() >= beta)) {
                    result = minimax(game, currentDepth, Integer.MIN_VALUE, Integer.MAX_VALUE,
                        maximizingPlayer, preferredMove, true, 0, true);
                }
                if (result.getMove() == null) {
                    break;
                }
                bestMove = result.getMove();
                preferredMove = bestMove; // Use the best move from the previous depth as the preferred move for the next depth
                previousScore = result.getScore();
                int score = maximizingPlayer ? previousScore : -previousScore;
                if (reportProgress != null) {
                    reportProgress.accept(new IterationInfo(currentDepth, score, nodes, System.nanoTime() - startNanos));
                }
                if (score == MATE_SCORE + currentDepth - 1) break;
            }
        } catch (SearchTimeout timeout) {
            //
        }

        //ScoredMove bestMove = minimax(game, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, maximizingPlayer);
        return bestMove;
    }
}
// null move pruning
// futility pruning
// reverse futility pruning
// fen support
// king safety check
// aspiration window
// codex resume 01a1ffc8-7740-7021-bf78-73e30831b025
