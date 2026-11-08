package Game;

public class UndoInfo {
    private Board previousBoard;
    private GameState previousState;
    private GameStatus previousStatus;

    public UndoInfo(Board board, GameState state, GameStatus status) {
        this.previousBoard = new Board(board);
        this.previousState = new GameState(state);
        this.previousStatus = status;
    }

    public Board getPreviousBoard() {
        return previousBoard;
    }

    public GameState getPreviousState() {
        return previousState;
    }

    public GameStatus getPreviousStatus() {
        return previousStatus;
    }
}
