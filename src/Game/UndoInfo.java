package Game;

public class UndoInfo {
    private Board previousBoard;
    private GameState previousState;

    public UndoInfo(Board board, GameState state) {
        this.previousBoard = new Board(board);
        this.previousState = new GameState(state);
    }

    public Board getPreviousBoard() {
        return previousBoard;
    }

    public GameState getPreviousState() {
        return previousState;
    }
}
