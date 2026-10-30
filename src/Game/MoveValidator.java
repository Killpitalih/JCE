package Game;

public class MoveValidator {
    private Board board;
    private GameState state;

    public MoveValidator(Board board, GameState state) {
        this.board = board;
        this.state = state;
    }

    public void updateGame(Board board, GameState state) {
        this.board = board;
        this.state = state;
    }

    private boolean isLegalByPieceRights() {
        return false;
    }

    private boolean isCheckAfterMove() {
        return false;
    }

    private boolean validateBasicConditions(int from, int to) { // condition for every piece, doesn depend on a piece
        if (!Board.validOutOfBounce(from, to)) return false;
        if (board.getPiece(from) == null) return false;
        if (state.nextColorMove() == board.getPiece(from).color()) return false;
        if (board.getPiece(from).color() != board.getPiece(to).color()) return false;

        return true;
    }

    public boolean isMoveLegal(int from, int to) {
        if (validateBasicConditions(from, to) && isLegalByPieceRights() && isCheckAfterMove()) return true;
        return false;
    }
}
