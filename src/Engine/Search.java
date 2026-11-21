package Engine;

import java.util.List;

import Game.Color;
import Game.Game;
import Game.GameStatus;
import Game.Move;

// actually, in future with bigger depth it could cause a problems. because we already have got legal moves list and doing makeMove we are checking all the way around from generation all possible moves and other stuff inside isMoveLegal()
public class Search {
    private ScoredMove minimax(Game game, int depth, int alpha, int beta, boolean maximizingPlayer) {
        GameStatus status = game.getGameStatus();
        
        if (status == GameStatus.CHECKMATE) {
            int score = game.nextMovingColor() == Color.WHITE
                ? -100_000 - 5 * depth  // muliplying depth by 5 to make sure that checkmate in fewer moves is better than checkmate in more moves, and avoid PST impact
                : 100_000 + 5 * depth;
        
            return new ScoredMove(null, score);
        }
        
        if (status == GameStatus.STALEMATE) {
            return new ScoredMove(null, 0);
        }
        
        if (depth < 1) {
            return new ScoredMove(null, Evaluator.evaluate(game.getBoardSnapshot()));
        }

        List<Move> legalMoves = game.getAllLegalMoves();
        ScoredMove bestMove = null;

        if (maximizingPlayer) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : legalMoves) {
                // game.makeMove(move.from(), move.to());
                boolean successful = move.promotion() == null
                    ? game.makeMove(move.from(), move.to())
                    : game.makeMove(move.from(), move.to(), move.promotion());
                
                if (!successful) {
                    throw new IllegalStateException("Generated legal move was rejected");
                }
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
            for (Move move : legalMoves) {
                //game.makeMove(move.from(), move.to());
                boolean successful = move.promotion() == null
                    ? game.makeMove(move.from(), move.to())
                    : game.makeMove(move.from(), move.to(), move.promotion());
                
                if (!successful) {
                    throw new IllegalStateException("Generated legal move was rejected");
                }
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

    public Move findBestMove(Game game, int depth) {
        boolean maximizingPlayer = game.nextMovingColor() == Color.WHITE;

        ScoredMove bestMove = minimax(game, depth, Integer.MIN_VALUE, Integer.MAX_VALUE, maximizingPlayer);
        return bestMove.getMove();
    }
}
