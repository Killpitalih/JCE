package Game.PiecesMovesGenerator;

import java.util.ArrayList;
import java.util.List;

import Game.Board;
import Game.GameState;
import Game.Piece;

public class KnightMoveGenerator implements MoveGenerator {
    private static final int[] OFFSETS = {17, 15, 10, 6, -17, -15, -10, -6};

    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new ArrayList<>();
        Piece movingPiece = board.getPiece(squareIndex);
        if (movingPiece == null) {
            return moves;
        }

        long destinations = board.knightDestinations(squareIndex, movingPiece.color());
        for (int offset : OFFSETS) {
            int target = squareIndex + offset;
            if (Board.validOutOfBounce(target) && (destinations & (1L << (target ^ 56))) != 0) {
                moves.add(target);
            }
        }
        return moves;
    }
}
