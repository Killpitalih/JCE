package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.GameState;
import Game.Piece;

public class KnightMoveGenerator implements MoveGenerator {
    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new java.util.ArrayList<>();
        int[] knightMoves = { 17, 15, 10, 6, -17, -15, -10, -6 };
        Piece movingPiece = board.getPiece(squareIndex);

        for (int move : knightMoves) {
            int targetSquare = squareIndex + move;
            if (Board.validOutOfBounce(targetSquare)) {

                Piece targetPiece = board.getPiece(targetSquare);

                if (targetPiece == null || targetPiece.color() != movingPiece.color()) {
                    int fromRank = squareIndex / 8;
                    int toRank = targetSquare / 8;
                    int fromFile = squareIndex % 8;
                    int toFile = targetSquare % 8;

                    int rankDiff = Math.abs(fromRank - toRank);
                    int fileDiff = Math.abs(fromFile - toFile);

                    if (!((rankDiff == 2 && fileDiff == 1) || (rankDiff == 1 && fileDiff == 2))) {
                        continue; // Skip invalid knight moves
                    }

                    moves.add(targetSquare);
                }
            }
        }
        return moves;
    }
}
