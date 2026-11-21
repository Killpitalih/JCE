package Engine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import Game.Board;
import Game.Color;
import Game.Game;
import Game.GameStatus;
import Game.Move;
import Game.PieceType;

// actually, in future with bigger depth it could cause a problems. because we already have got legal moves list and doing makeMove we are checking all the way around from generation all possible moves and other stuff inside isMoveLegal()
public class Search {
    //Map<Long, TranspositionEntry> transpositionTable = new HashMap<>();
    private ScoredMove minimax(Game game, int depth, int alpha, int beta, boolean maximizingPlayer) {
        GameStatus status = game.getGameStatus();
        
        if (status == GameStatus.CHECKMATE) {
            int score = game.nextMovingColor() == Color.WHITE
                ? -100_000 - depth
                : 100_000 + depth;
        
            return new ScoredMove(null, score);
        }
        
        if (status == GameStatus.STALEMATE) {
            return new ScoredMove(null, 0);
        }
        
        if (depth < 1) {
            //return new ScoredMove(null, Evaluator.evaluate(game.getBoardSnapshot()));
            return new ScoredMove(null, quiescence(game, alpha, beta, 0)); // Quiescence search
        }

        List<ScoredMove> legalMoves = orderedMoves(game, game.getBoardSnapshot(), false);
        ScoredMove bestMove = null;

        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (ScoredMove candidate : legalMoves) {
                Move move = candidate.getMove();
                // game.makeMove(move.from(), move.to());
                game.makeMoveUnchecked(move);
                //
                ScoredMove evalMove = minimax(game, depth - 1, alpha, beta, false);
                game.undoLastMove();

                if (evalMove.getScore() > maxEval) {
                    maxEval = evalMove.getScore();
                    bestMove = new ScoredMove(move, maxEval);
                }
                alpha = Math.max(alpha, evalMove.getScore());
                if (beta <= alpha) {
                    break; // Beta cut-off
                }
            }
            return bestMove;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (ScoredMove candidate : legalMoves) {
                Move move = candidate.getMove();
                //game.makeMove(move.from(), move.to());
                game.makeMoveUnchecked(move);
                //
                ScoredMove evalMove = minimax(game, depth - 1, alpha, beta, true);
                game.undoLastMove();

                if (evalMove.getScore() < minEval) {
                    minEval = evalMove.getScore();
                    bestMove = new ScoredMove(move, minEval);
                }
                beta = Math.min(beta, evalMove.getScore());
                if (beta <= alpha) {
                    break; // Alpha cut-off
                }
            }
            return bestMove;
        }
    }

    private int quiescence(Game game, int alpha, int beta, int ply) {
        GameStatus status = game.getGameStatus();
        boolean maximizing = game.nextMovingColor() == Color.WHITE;

        if (status == GameStatus.CHECKMATE) {
            return maximizing ? -100_000 + ply : 100_000 - ply;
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
        boolean maximizingPlayer = game.nextMovingColor() == Color.WHITE;

        ScoredMove bestMove = minimax(game, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, maximizingPlayer);
        return bestMove.getMove();
    }
}
// codex resume 01a1ffc8-7740-7021-bf78-73e30831b025
