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

        int direction = movingPiece.color() == Color.WHITE ? -1 : 1;
        int startRank = movingPiece.color() == Color.WHITE ? 6 : 1;

        // Forward move
        int forwardSquare = squareIndex + direction * 8;
        if (Board.validOutOfBounce(forwardSquare) && board.getPiece(forwardSquare) == null) {
            moves.add(forwardSquare);

            // Double move from starting position
            if (squareIndex / 8 == startRank) {
                int doubleForwardSquare = squareIndex + direction * 16;
                if (Board.validOutOfBounce(doubleForwardSquare) && board.getPiece(doubleForwardSquare) == null) {
                    moves.add(doubleForwardSquare);
                }
            }
        }

        // Captures
        moves.addAll(generateCaptureMoves(squareIndex, board));

        // En passant
        int enPassantPawnSquare = state.getEnPassantPawnSquare();
        if (enPassantPawnSquare != -1 && Math.abs(enPassantPawnSquare % 8 - squareIndex % 8) == 1 && enPassantPawnSquare / 8 == squareIndex / 8) {
            moves.add(enPassantPawnSquare + direction * 8);
        }

        return moves;
    }

    public List<Integer> generateCaptureMoves(int squareIndex, Board board) {
        List<Integer> moves = new java.util.ArrayList<>();
        Piece movingPiece = board.getPiece(squareIndex);

        int direction = movingPiece.color() == Color.WHITE ? -1 : 1;
        // Captures
        int[] captureOffsets = { direction * 8 - 1, direction * 8 + 1 };
        for (int offset : captureOffsets) {
            int targetSquare = squareIndex + offset;
            if (Board.validOutOfBounce(targetSquare)) {
                // Prevent wrapping around the board
                if (Math.abs(targetSquare % 8 - squareIndex % 8) != 1) continue;

                Piece targetPiece = board.getPiece(targetSquare);
                if (targetPiece != null && targetPiece.color() != movingPiece.color()) {
                    moves.add(targetSquare);
                }
            }
        }
        return moves;
    }
}
