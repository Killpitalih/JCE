package Engine;

import Game.Board;
import Game.Color;
import Game.Piece;

public class Evaluator {
    static public int evaluate(Board board) {
        int score = 0;
        for (int i = 0; i < 64; i++) {
            Piece piece = board.getPiece(i);
            if (piece != null) {
                int pieceValue = switch (piece.type()) {
                    case PAWN -> 100;
                    case KNIGHT -> 320;
                    case BISHOP -> 330;
                    case ROOK -> 500;
                    case QUEEN -> 900;
                    case KING -> 20000;
                };
                score += piece.color() == Color.WHITE ? pieceValue : -pieceValue;
            }
        }
        return score;
    }
}
