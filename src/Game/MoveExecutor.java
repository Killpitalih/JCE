package Game;

public class MoveExecutor {
    private static void applyCastling(Board board, Move move) {
        int from = move.from();
        int to = move.to();

        board.move(from, to);
        // Rook moving
        switch (to) {
            case 62 -> board.move(63, 61); // White kingside
            case 58 -> board.move(56, 59); // White queenside
            case 6 -> board.move(7, 5);     // Black kingside
            case 2 -> board.move(0, 3);     // Black queenside
        }
    }

    private static void applyEnPassant(Board board, GameState state, Move move) {
        int from = move.from();
        int to = move.to();

        board.move(from, to);
        board.setPiece(state.getEnPassantPawnSquare(), null);
    }

    static boolean isCastling(Board board, Move move) {
        int from = move.from();
        int to = move.to();

        Piece piece = board.getPiece(from);
    
        if (piece.type() != PieceType.KING) return false;
    
        int initialKingPosition = piece.color() == Color.WHITE ? 60 : 4;
    
        return from == initialKingPosition
            && Math.abs(to - from) == 2;
    }

    static boolean isEnPassant(Board board, GameState state, Move move) {
        int from = move.from();
        int to = move.to();
        Piece movingPiece = board.getPiece(from);
    
        if (movingPiece.type() != PieceType.PAWN) return false;
        if (board.getPiece(to) != null) return false;
    
        int enPassantPawnSquare = state.getEnPassantPawnSquare();
        if (enPassantPawnSquare == -1) return false;
    
        int direction = movingPiece.color() == Color.WHITE ? -1 : 1;
    
        return to == enPassantPawnSquare + direction * 8;
    }

    protected static void applyMove(Board board, GameState state, Move move) {
        int from = move.from();
        int to = move.to();

        if (isCastling(board, move)) {
            applyCastling(board, move);
        } else if (isEnPassant(board, state, move)) {
            applyEnPassant(board, state, move);
        } else {
            board.move(from, to);
        }
    }
}
