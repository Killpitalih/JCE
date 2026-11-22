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
    private final Map<Long, TranspositionEntry> transpositionTable = new HashMap<>();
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

    private ScoredMove minimax(Game game, int depth, int alpha, int beta, boolean maximizingPlayer, Move preferredMove) {
        checkTime();
        nodes++;

        GameStatus status = game.getGameStatus();
        
        if (status == GameStatus.CHECKMATE) {
            int score = game.nextMovingColor() == Color.WHITE
                ? -MATE_SCORE - depth
                : MATE_SCORE + depth;
        
            return new ScoredMove(null, score);
        }
        
        if (status == GameStatus.STALEMATE || status == GameStatus.DRAW) {
            return new ScoredMove(null, 0);
        }
        
        if (depth < 1) {
            //return new ScoredMove(null, Evaluator.evaluate(game.getBoardSnapshot()));
            return new ScoredMove(null, quiescence(game, alpha, beta, 0)); // Quiescence search
        }

        long key = game.positionKey();
        TranspositionEntry entry = transpositionTable.get(key);
        if (entry != null && entry.depth() == depth && Math.abs((long) entry.score()) < MATE_THRESHOLD) {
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

        List<ScoredMove> legalMoves = orderedMoves(game, game.getBoardSnapshot(), false);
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

        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (ScoredMove candidate : legalMoves) {
                Move move = candidate.getMove();
                // game.makeMove(move.from(), move.to());
                game.makeMoveUnchecked(move);
                ScoredMove evalMove;
                //
                try {
                    evalMove = minimax(game, depth - 1, alpha, beta, false, null);
                } finally {
                    game.undoLastMove();
                }

                if (evalMove.getScore() > maxEval) {
                    maxEval = evalMove.getScore();
                    bestMove = new ScoredMove(move, maxEval);
                }
                alpha = Math.max(alpha, evalMove.getScore());
                if (beta <= alpha) {
                    break; // Beta cut-off
                }
            }
        } else {
            int minEval = Integer.MAX_VALUE;
            for (ScoredMove candidate : legalMoves) {
                Move move = candidate.getMove();
                //game.makeMove(move.from(), move.to());
                game.makeMoveUnchecked(move);
                ScoredMove evalMove;
                //
                try {
                    evalMove = minimax(game, depth - 1, alpha, beta, true, null);
                } finally {
                    game.undoLastMove();
                }

                if (evalMove.getScore() < minEval) {
                    minEval = evalMove.getScore();
                    bestMove = new ScoredMove(move, minEval);
                }
                beta = Math.min(beta, evalMove.getScore());
                if (beta <= alpha) {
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

        for (ScoredMove candidate : orderedMoves(game, board, !inCheck)) {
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

    private List<ScoredMove> orderedMoves(Game game, Board board, boolean tacticalOnly) {
        List<Move> legalMoves = game.getAllLegalMoves();
        List<ScoredMove> ordered = new ArrayList<>(legalMoves.size());
        for (Move move : legalMoves) {
            PieceType attacker = board.getPiece(move.from()).type();
            var target = board.getPiece(move.to());
            PieceType victim = target == null ? null : target.type();
            if (victim == null && attacker == PieceType.PAWN && move.from() % 8 != move.to() % 8) {
                victim = PieceType.PAWN; // En passant lands on an empty square.
            }

            int priority = 0;
            if (victim != null) {
                // Favor valuable victims first, then cheaper attackers.
                priority = 8 * orderingValue(victim) - orderingValue(attacker);
            }
            if (move.promotion() != null) {
                priority += 100 + orderingValue(move.promotion());
            }
            if (!tacticalOnly || priority > 0) {
                ordered.add(new ScoredMove(move, priority));
            }
        }
        ordered.sort(Comparator.comparingInt(ScoredMove::getScore).reversed());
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

        transpositionTable.clear();

        List<Move> legalMoves = game.getAllLegalMoves();
        if (legalMoves.isEmpty()) {
            return null;
        }

        boolean maximizingPlayer = game.nextMovingColor() == Color.WHITE;
        Move bestMove = legalMoves.get(0); // Fallback if depth 1 runs out of time .
        Move preferredMove = null;

        try {
            for (int currentDepth = 1; currentDepth <= depth; currentDepth++) {
                ScoredMove result = minimax(game, currentDepth, Integer.MIN_VALUE, Integer.MAX_VALUE, maximizingPlayer, preferredMove);
                if (result.getMove() == null) {
                    break;
                }
                bestMove = result.getMove();
                preferredMove = bestMove; // Use the best move from the previous depth as the preferred move for the next depth
                if (reportProgress != null) {
                    int score = maximizingPlayer ? result.getScore() : -result.getScore();
                    reportProgress.accept(new IterationInfo(currentDepth, score, nodes, System.nanoTime() - startNanos));
                }
            }
        } catch (SearchTimeout timeout) {
            //
        }

        //ScoredMove bestMove = minimax(game, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, maximizingPlayer);
        return bestMove;
    }
}
// codex resume 01a1ffc8-7740-7021-bf78-73e30831b025
