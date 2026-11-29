package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.GameState;
import Game.Piece;

public class QueenMoveGenerator implements MoveGenerator {
    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new java.util.ArrayList<>();
        Piece movingPiece = board.getPiece(squareIndex);

        long destinations = board.queenDestinations (squareIndex, movingPiece.color());
        while (destinations != 0L) {
            moves.add(Long.numberOfTrailingZeros(destinations) ^ 56);
            destinations &= destinations - 1L;
        }

        return moves;
    }
}
