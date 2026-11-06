package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.Color;
import Game.GameState;
import Game.Piece;

public class KingMoveGenerator implements MoveGenerator {
    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new java.util.ArrayList<>();
        Piece movingPiece = board.getPiece(squareIndex);

        moves.addAll(generateOrdinaryMoves(squareIndex, board));

        // castle
        // true means that rook have move or taken and king also hasnt move. false means that rook has moved or has taken or king moved. So all I need to check whether between them is nothing hinder to move.
        boolean queenSidePossible = Color.WHITE == movingPiece.color() ? state.canWhiteCastleQueenside() : state.canBlackCastleQueenside();
        boolean kingSidePossible  = Color.WHITE == movingPiece.color() ? state.canWhiteCastleKingside()  : state.canBlackCastleKingside();

        if (queenSidePossible && board.getPiece(squareIndex - 1) == null && board.getPiece(squareIndex - 2) == null && board.getPiece(squareIndex - 3) == null) {
            moves.add(squareIndex - 2);
        }

        if (kingSidePossible && board.getPiece(squareIndex + 1) == null && board.getPiece(squareIndex + 2) == null) {
            moves.add(squareIndex + 2);
        }

        return moves;
    }

    public List<Integer> generateOrdinaryMoves(int squareIndex, Board board) {
        List<Integer> moves = new java.util.ArrayList<>();
        int[] directions = {-9, -8, -7, -1, 1, 7, 8, 9}; // All possible king moves
        Piece movingPiece = board.getPiece(squareIndex);

        for (int direction : directions) {
            int targetSquare = squareIndex + direction;
            if (Board.validOutOfBounce(targetSquare)) {
                // Prevent wraping around the board
                int rankDiff = Math.abs(targetSquare / 8 - squareIndex / 8);
                int fileDiff = Math.abs(targetSquare % 8 - squareIndex % 8);
                
                if (rankDiff > 1 || fileDiff > 1) {
                    continue;
                }
                Piece targetPiece = board.getPiece(targetSquare);
                if (targetPiece == null || targetPiece.color() != movingPiece.color()) {
                    moves.add(targetSquare);
                }
            }
        }
        return moves;
    }
}
