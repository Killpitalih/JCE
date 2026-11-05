package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.GameState;
import Game.Piece;

public class BishopMoveGenerator implements MoveGenerator {
    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new java.util.ArrayList<>();
        int[] directions = { 9, 7, -9, -7 }; // Diagonal directions
        Piece movingPiece = board.getPiece(squareIndex);

        for (int direction : directions) {
            int targetSquare = squareIndex;

            while (true) {
                targetSquare += direction;

                if (!Board.validOutOfBounce(targetSquare)) {
                    break;
                }
                if ((direction == 9 || direction == -7)
                    && targetSquare % 8 <= squareIndex % 8) {
                    break;
                }
                if ((direction == 7 || direction == -9)
                    && targetSquare % 8 >= squareIndex % 8) {
                    break;
                }

                Piece targetPiece = board.getPiece(targetSquare);

                if (targetPiece == null) {
                    moves.add(targetSquare);
                } else if (targetPiece.color() != movingPiece.color()) {
                    moves.add(targetSquare);
                    break; // Can't move past an opponent's piece
                } else {
                    break; // Can't move past own piece
                }
            }
        }

        return moves;
    }
}
