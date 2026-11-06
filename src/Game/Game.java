package Game;

import java.util.Stack;

public class Game {
    private Board board;
    private GameState state;
    private MoveValidator validator;

    private Stack<UndoInfo> history;

    public Game() {
        this.board = new Board();
        this.state = new GameState();

        this.validator = new MoveValidator(board, state);
        this.history = new Stack<>();
    }

    private void updateGameState() {
        state.switchTurn();
        // update castle rules if rooks or kings moved, means from and to
        // enpassant
    }

    public boolean makeMove(int from, int to) {
        // Validate Move
        if (!validator.isMoveLegal(from, to)) return false;

        // Save Previous state
        history.push(new UndoInfo(board, state));
        
        // Make move
        board.move(from, to); // gotta be sth different for castling, promotion and en-passant

        // Update game state
        updateGameState(); 

        return true;
    }

    public boolean undoLastMove() {
        if (history.empty()) return false;

        UndoInfo previous = history.pop();

        board = new Board(previous.getPreviousBoard());
        state = new GameState(previous.getPreviousState());

        validator.updateGame(board, state);

        return true;
    }
}
