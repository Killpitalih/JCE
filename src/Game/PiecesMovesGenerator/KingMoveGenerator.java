package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.Color;
import Game.GameState;
import Game.Piece;

public class KingMoveGenerator implements MoveGenerator {
    // Board square 0 is a8. Occupancy bit 0 is a1 (square index ^ 56).
    private static final long WHITE_KINGSIDE_PATH = (1L << 5) | (1L << 6);
    private static final long WHITE_QUEENSIDE_PATH = (1L << 1) | (1L << 2) | (1L << 3);
    private static final long BLACK_KINGSIDE_PATH = WHITE_KINGSIDE_PATH << 56;
    private static final long BLACK_QUEENSIDE_PATH = WHITE_QUEENSIDE_PATH << 56;

    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new java.util.ArrayList<>();
        Piece movingPiece = board.getPiece(squareIndex);

        moves.addAll(generateOrdinaryMoves(squareIndex, board, movingPiece));

        // castle
        // true means that rook have move or taken and king also hasnt move. false means that rook has moved or has taken or king moved. So all I need to check whether between them is nothing hinder to move.
        long occupied = board.getOccupiedSquares();
        boolean queenSidePossible = Color.WHITE == movingPiece.color() ? state.canWhiteCastleQueenside() : state.canBlackCastleQueenside();
        boolean kingSidePossible  = Color.WHITE == movingPiece.color() ? state.canWhiteCastleKingside()  : state.canBlackCastleKingside();

        boolean white = movingPiece.color() == Color.WHITE;
        long queenSidePath = white ? WHITE_QUEENSIDE_PATH : BLACK_QUEENSIDE_PATH;
        long kingSidePath = white ? WHITE_KINGSIDE_PATH : BLACK_KINGSIDE_PATH;
        
        if (queenSidePossible && (occupied & queenSidePath) == 0L) {
            moves.add(squareIndex - 2);
        }
        if (kingSidePossible && (occupied & kingSidePath) == 0L) {
            moves.add(squareIndex + 2);
        }

        return moves;
    }

    public List<Integer> generateOrdinaryMoves(int squareIndex, Board board, Piece movingPiece) {
        List<Integer> moves = new java.util.ArrayList<>();
        long destinations = board.kingDestinations(squareIndex, movingPiece.color());
        while (destinations != 0L) {
            moves.add(Long.numberOfTrailingZeros(destinations) ^ 56);
            destinations &= destinations - 1L;
        }
        return moves;
    }
}
