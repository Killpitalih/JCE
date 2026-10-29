package Game;

import java.util.Arrays;

public class Board {
    private Piece[] board = new Piece[64];

    public void initialization() {
        Arrays.fill(board, null);

        PieceType[] backRank = {
            PieceType.ROOK,
            PieceType.KNIGHT,
            PieceType.BISHOP,
            PieceType.QUEEN,
            PieceType.KING,
            PieceType.BISHOP,
            PieceType.KNIGHT,
            PieceType.ROOK
        };

        // Black back rank: indexes 0-7
        for (int i = 0; i < 8; i++) {
            board[i] = new Piece(backRank[i], Color.BLACK);
        }

        // Black pawns: indexes 8-15
        for (int i = 8; i < 16; i++) {
            board[i] = new Piece(PieceType.PAWN, Color.BLACK);
        }

        // White pawns: indexes 48-55
        for (int i = 48; i < 56; i++) {
            board[i] = new Piece(PieceType.PAWN, Color.WHITE);
        }

        // White back rank: indexes 56-63
        for (int i = 56; i < 64; i++) {
            board[i] = new Piece(backRank[i], Color.WHITE);
        }
    }

    public void move(int from, int to) {
        if (from < 0 || from >= 64 || to < 0 || to >= 64) {
            throw new IllegalArgumentException("Invalid square index");
        }
        
        this.board[to] = this.board[from];
        this.board[from] = null;
    }

    public void setPiece(int squareIndex, Piece piece) { // for en-passant and maybe promotion.
        this.board[squareIndex] = piece;
    }

    public Piece getPiec(int squareIndex) {
        return board[squareIndex];
    }
}
