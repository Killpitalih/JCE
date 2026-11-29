package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.Color;
import Game.GameState;
import Game.Piece;

public class PawnMoveGenerator implements MoveGenerator {
    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new java.util.ArrayList<>();
        Piece movingPiece = board.getPiece(squareIndex);

        if (movingPiece == null) return moves; 

        int direction = movingPiece.color() == Color.WHITE ? -1 : 1;

        // Moves with bitBoard
        long destinations = board.pawnDestinations(squareIndex, movingPiece.color());
        while (destinations != 0L) {
            moves.add(Long.numberOfTrailingZeros(destinations) ^ 56);
            destinations &= destinations - 1L;
        }

        // En passant
        int enPassantPawnSquare = state.getEnPassantPawnSquare();
        if (enPassantPawnSquare != -1 && Math.abs(enPassantPawnSquare % 8 - squareIndex % 8) == 1 && enPassantPawnSquare / 8 == squareIndex / 8) {
            moves.add(enPassantPawnSquare + direction * 8);
        }

        return moves;
    }
}
