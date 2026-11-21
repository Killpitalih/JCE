package Engine;

import Game.Board;
import Game.Color;
import Game.Piece;

public class Evaluator {
    static public int evaluate(Board board) {
        int materialScore = evaluateMaterial(board);
        // Add more evaluation factors here (e.g., piece-square tables, king safety, etc.)
        return materialScore;
    }

    static private int evaluateMaterial(Board board) {
        int score = 0;
        int gamePhase = getGamePhase(board);

        for (int i = 0; i < 64; i++) {
            Piece piece = board.getPiece(i);

            if (piece == null) {
                continue;
            }

            int materialValue = switch (piece.type()) {
                case PAWN -> 100;
                case KNIGHT -> 320;
                case BISHOP -> 330;
                case ROOK -> 500;
                case QUEEN -> 900;
                case KING -> 0;
            };

            int positionalValue =
                PieceSquareTables.getPositionValue(piece, i, gamePhase);

            int totalValue = materialValue + positionalValue;

            score += piece.color() == Color.WHITE
                ? totalValue
                : -totalValue;
        }

        return score;
    }

    private static int getGamePhase(Board board) {
        int phase = 0;
    
        for (int i = 0; i < 64; i++) {
            Piece piece = board.getPiece(i);
    
            if (piece == null) {
                continue;
            }
    
            phase += switch (piece.type()) {
                case KNIGHT, BISHOP -> 1;
                case ROOK -> 2;
                case QUEEN -> 4;
                default -> 0;
            };
        }
    
        return Math.min(phase, 24);
    }
}

/*
 * Piece mobility: How many useful squares can a piece move to?
 * Open files: Reward rooks on files without pawns.
 * Pawn structure: Detect isolated, doubled, and passed pawns.
 * King safety: Evaluate threats and the protection around each king.  
 * Check whether move would destroy castling rights or expose the king to checks.
*/
