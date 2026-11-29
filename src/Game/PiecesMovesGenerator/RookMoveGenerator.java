package Game.PiecesMovesGenerator;

import Game.Board;
import Game.GameState;
import Game.Piece;

public class RookMoveGenerator implements MoveGenerator {
    @Override
    public java.util.List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        java.util.List<Integer> moves = new java.util.ArrayList<>();
        Piece movingPiece = board.getPiece(squareIndex);

        long destinations = board.rookDestinations(squareIndex, movingPiece.color());
        while (destinations != 0L) {
            moves.add(Long.numberOfTrailingZeros(destinations) ^ 56);
            destinations &= destinations - 1L;
        }
        return moves;
    }
}
