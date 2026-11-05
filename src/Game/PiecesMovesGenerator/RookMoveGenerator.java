package Game.PiecesMovesGenerator;

import Game.Board;
import Game.GameState;
import Game.Piece;

public class RookMoveGenerator implements MoveGenerator {
    @Override
    public java.util.List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        java.util.List<Integer> moves = new java.util.ArrayList<>();
        int[] directions = { 8, -8, 1, -1 }; // Down, Up, Right, Left
        Piece movingPiece = board.getPiece(squareIndex);

        for (int direction : directions) {
            int targetSquare = squareIndex;

            while (true) {
                targetSquare += direction;

                if (!Board.validOutOfBounce(targetSquare)) {
                    break;
                }
                if ((direction == 1 || direction == -1)
                    && targetSquare / 8 != squareIndex / 8) {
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
