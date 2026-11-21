package Engine;

import Game.Piece;

public class PieceSquareTables {
    private static final int[] KNIGHT_TABLE = {
        -50, -40, -30, -30, -30, -30, -40, -50,
        -40, -20, 0, 0, 0, 0, -20, -40,
        -30, 0, 10, 15, 15, 10, 0, -30,
        -30, 5, 15, 20, 20, 15, 5, -30,
        -30, 0, 15, 20, 20, 15, 0, -30,
        -30, 5, 10, 15, 15, 10, 5, -30,
        -40, -20, 0, 5, 5, 0, -20, -40,
        -50,-40,-30,-30,-30,-30,-40,-50
    };

    private static final int[] PAWN_TABLE = {
        0,   0,  0,  0,  0,  0,  0,  0,
        50, 50, 50, 50, 50, 50, 50, 50,
        15, 15, 20, 25, 25, 20, 15, 15,
        10, 10, 15, 25, 25, 15, 10, 10,
        5,   5, 10, 20, 20, 10,  5,  5,
        0,   0,  5, 10, 10,  5,  0,  0,
        0,   0,  0,  0,  0,  0,  0,  0,
        0,   0,  0,  0,  0,  0,  0,  0
    };

    private static final int[] BISHOP_TABLE = {
        -20, -10, -10, -10, -10, -10, -10, -20,
        -10,   5,   0,   0,   0,   0,   5, -10,
        -10,  10,  10,  10,  10,  10,  10, -10,
        -10,   0,  10,  10,  10,  10,   0, -10,
        -10,   5,   5,  10,  10,   5,   5, -10,
        -10,   0,   5,  10,  10,   5,   0, -10,
        -10,   0,   0,   0,   0,   0,   0, -10,
        -20, -10, -10, -10, -10, -10, -10, -20
    };

    private static final int[] ROOK_TABLE = {
          0,  0,  0,  5,  5,  0,  0,  0,
          5, 10, 10, 10, 10, 10, 10,  5,
         -5,  0,  0,  0,  0,  0,  0, -5,
         -5,  0,  0,  0,  0,  0,  0, -5,
         -5,  0,  0,  0,  0,  0,  0, -5,
         -5,  0,  0,  0,  0,  0,  0, -5,
         -5,  0,  0,  0,  0,  0,  0, -5,
          0,  0,  0,  5,  5,  0,  0,  0
    };

    private static final int[] QUEEN_TABLE = {
        -20, -10, -10, -5, -5, -10, -10, -20,
        -10,   0,   0,  0,  0,   0,   0, -10,
        -10,   0,   5,  5,  5,   5,   0, -10,
         -5,   0,   5,  5,  5,   5,   0,  -5,
         -5,   0,   5,  5,  5,   5,   0,  -5,
        -10,   0,   5,  5,  5,   5,   0, -10,
        -10,   0,   0,  0,  0,   0,   0, -10,
        -20, -10, -10, -5, -5, -10, -10, -20
    };

    private static final int[] KING_MIDDLEGAME = {
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -30, -40, -40, -50, -50, -40, -40, -30,
        -20, -30, -30, -40, -40, -30, -30, -20,
        -10, -20, -20, -20, -20, -20, -20, -10,
         20,  20,   0,   0,   0,   0,  20,  20,
         20,  30,  10,   0,   0,  10,  30,  20
    };
    
    private static final int[] KING_ENDGAME = {
        -50, -40, -30, -20, -20, -30, -40, -50,
        -30, -20, -10,   0,   0, -10, -20, -30,
        -30, -10,  20,  30,  30,  20, -10, -30,
        -30, -10,  30,  40,  40,  30, -10, -30,
        -30, -10,  30,  40,  40,  30, -10, -30,
        -30, -10,  20,  30,  30,  20, -10, -30,
        -30, -30,   0,   0,   0,   0, -30, -30,
        -50, -30, -30, -30, -30, -30, -30, -50
    };

    public static int getPositionValue(Piece pieceType, int squareIndex, int gamePhase) {
        int tableIndex = pieceType.color() == Game.Color.WHITE ? squareIndex : squareIndex ^ 56; // Flip the index for black pieces
        switch (pieceType.type()) {
            case KNIGHT: // Knight
                return KNIGHT_TABLE[tableIndex];
            case PAWN: // Pawn
                return PAWN_TABLE[tableIndex];
            case BISHOP: // Bishop
                return BISHOP_TABLE[tableIndex];
            case ROOK: // Rook
                return ROOK_TABLE[tableIndex];
            case QUEEN: // Queen
                return QUEEN_TABLE[tableIndex];
            case KING: // King
                int mg = KING_MIDDLEGAME[tableIndex];
                int eg = KING_ENDGAME[tableIndex];
            
                return (mg * gamePhase + eg * (24 - gamePhase)) / 24; // Interpolate between middlegame and endgame tables
            default:
                return 0;
        }
    }
}
