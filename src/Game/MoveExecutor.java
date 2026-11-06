package Game;

public class MoveExecutor {
    public static void applyCastling(Board board, int from, int to) {
        board.move(from, to);
        // Rook moving TODO
    }

    public static void applyEnPassant(Board board, GameState state, int from, int to) {
        board.move(from, to);
        board.setPiece(state.getEnPassantPawnSquare(), null);
    }

}
