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

    private void updateGameState(int from, int to) {
        state.switchTurn();
        updateEnPassantSquare(from, to);
    }

    private void updateCastlingRights(int from, int to) {
        if (from == 60) { // White King
            state.removeWhiteKingCastleRight();
            state.removeWhiteQueenCastleRight();
        } else if (from == 63) { // White Rook Kingside
            state.removeWhiteKingCastleRight();
        } else if (from == 56) { // White Rook Queenside
            state.removeWhiteQueenCastleRight();
        } else if (from == 4) { // Black King
            state.removeBlackKingCastleRight();
            state.removeBlackQueenCastleRight();
        } else if (from == 7) { // Black Rook Kingside
            state.removeBlackKingCastleRight();
        } else if (from == 0) { // Black Rook Queenside
            state.removeBlackQueenCastleRight();
        }
        if (to == 63) { // White Rook Kingside captured
            state.removeWhiteKingCastleRight();
        } else if (to == 56) { // White Rook Queenside captured
            state.removeWhiteQueenCastleRight();
        } else if (to == 7) { // Black Rook Kingside captured
            state.removeBlackKingCastleRight();
        } else if (to == 0) { // Black Rook Queenside captured
            state.removeBlackQueenCastleRight();
        }
    }

    private void updateEnPassantSquare(int from, int to) {
        Piece piece = board.getPiece(to);
        if (piece.type() == PieceType.PAWN && Math.abs(to - from) == 16) {
            state.setEnPassantPawnSquare(to);
        } else {
            state.setEnPassantPawnSquare(-1);
        }
    }

    public boolean makeMove(int from, int to) {
        // Validate Move
        if (!validator.isMoveLegal(from, to)) return false;

        // Save Previous state
        history.push(new UndoInfo(board, state));
        
        // Make move
        updateCastlingRights(from, to);
        MoveExecutor.applyMove(board, state, from, to);

        // Update game state
        updateGameState(from, to); 

        return true;
    }

    public boolean makeMove(int from, int to, PieceType promotionType) {
        // Validate Move
        if (!validator.isMoveLegal(from, to, promotionType)) return false;

        // Save Previous state
        history.push(new UndoInfo(board, state));
        
        // Make move
        updateCastlingRights(from, to);
        MoveExecutor.applyMove(board, state, from, to);

        // Handle Promotion
        if (board.getPiece(to).type() == PieceType.PAWN && (to / 8 == 0 || to / 8 == 7)) {
            board.setPiece(to, new Piece(promotionType, board.getPiece(to).color()));
        }

        // Update game state
        updateGameState(from, to); 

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
