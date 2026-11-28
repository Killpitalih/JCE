package Game;

import java.util.List;
import java.util.Random;
import java.util.Stack;

public class Game {
    private Board board;
    private GameState state;
    private MoveValidator validator;
    private GameStatus status;

    private Stack<UndoInfo> history;

    private static final long[][][] PIECE_KEYS = new long[Color.values().length][PieceType.values().length][64]; // [color][pieceType][square]
    private static final long BLACK_TO_MOVE_KEY;
    private static final long[] CASTLING_KEYS = new long[4];
    private static final long[] EN_PASSANT_KEYS = new long[64];

    static {
        Random random = new Random(42L);

        for (long[][] colorKeys : PIECE_KEYS) {
            for (long[] pieceKeys : colorKeys) {
                for (int i = 0; i < 64; i++) {
                    pieceKeys[i] = random.nextLong();
                }
            }
        }

        BLACK_TO_MOVE_KEY = random.nextLong();
        
        for (int i = 0; i < CASTLING_KEYS.length; i++) {
            CASTLING_KEYS[i] = random.nextLong();
        }

        for (int i = 0; i < EN_PASSANT_KEYS.length; i++) {
            EN_PASSANT_KEYS[i] = random.nextLong();
        }
    }

    public Game() {
        this.board = new Board();
        this.state = new GameState();
        this.status = GameStatus.ONGOING;

        this.validator = new MoveValidator(board, state);
        this.history = new Stack<>();
    }

    private void updateGameState(Move move, boolean refreshStatus) {
        state.switchTurn();
        updateEnPassantSquare(move);
        if (refreshStatus) {
            updateGameStatus();
        }
    }

    private void updateCastlingRights(Move move) {
        int from = move.from();
        int to = move.to();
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

    private void updateEnPassantSquare(Move move) {
        int from = move.from();
        int to = move.to();

        Piece piece = board.getPiece(to);
        if (piece.type() == PieceType.PAWN && Math.abs(to - from) == 16) {
            state.setEnPassantPawnSquare(to);
        } else {
            state.setEnPassantPawnSquare(-1);
        }
    }

    private void updateGameStatus() {
        if (validator.isKingInCheck(board)) {
            if (!validator.hasAnyLegalMoves()) {
                status = GameStatus.CHECKMATE;
            } else {
                status = GameStatus.CHECK;
            }
        } else {
            if (!validator.hasAnyLegalMoves()) {
                status = GameStatus.STALEMATE;
            } else {
                status = GameStatus.ONGOING;
            }
        }
    }
    
    public boolean makeMove(int from, int to) {
        return makeMove(new Move(from, to));
    }
    public boolean makeMove(int from, int to, PieceType promotionType) {
        return makeMove(new Move(from, to, promotionType));
    }

    public boolean makeMove(Move move) {
        // Validate Move
        if (status == GameStatus.STALEMATE || status == GameStatus.CHECKMATE) return false;
        if (!validator.isMoveLegal(move)) return false;

        applyMoveInternal(move, true);

        return true;
    }


    public void makeMoveUnchecked(Move move) {
        makeMoveUnchecked(move, true);
    }

    public void makeMoveUnchecked(Move move, boolean refreshStatus) {
        applyMoveInternal(move, refreshStatus);
    }

    private void applyMoveInternal(Move move, boolean refreshStatus) {
        // Save previous state
        history.push(new UndoInfo(board, state, status));
    
        // Execute move
        updateCastlingRights(move);
        MoveExecutor.applyMove(board, state, move);
    
        // Handle promotion
        if (move.promotion() != null) {
            Piece piece = board.getPiece(move.to());
    
            board.setPiece(
                move.to(),
                new Piece(move.promotion(), piece.color())
            );
        }
    
        // Update game state
        updateGameState(move, refreshStatus);
    }

    public boolean undoLastMove() {
        if (history.empty()) return false;

        UndoInfo previous = history.pop();

        board = new Board(previous.getPreviousBoard());
        state = new GameState(previous.getPreviousState());
        status = previous.getPreviousStatus();

        validator.updateGame(board, state);

        return true;
    }

    public GameStatus getGameStatus() {
        return status;
    }

    public boolean isSideToMoveInCheck() {
        return validator.isKingInCheck(board);
    }

    public List<Move> getAllLegalMoves() {
        return validator.getAllLegalMoves();
    }

    public List<Move> getAllTacticalLegalMoves() {
        return validator.getAllTacticalLegalMoves();
    }

    public Color nextMovingColor() {
        return state.getNextColorMove();
    }

    public Board getBoardSnapshot() {
        return new Board(board);
    }

    public record NullMoveState(GameState state, GameStatus status) {}

    public NullMoveState makeNullMove() {
        NullMoveState previous = new NullMoveState(state, status);
        state = new GameState(state);
        state.switchTurn();
        state.clearEnPassantPawnSquare();
        validator.updateGame(board, state);
        updateGameStatus();
        return previous;
    }

    public void undoNullMove(NullMoveState previous) {
        state = previous.state();
        status = previous.status();
        validator.updateGame(board, state);
    }

    public void fenPosition(String fen) {
        Board loadedBoard = new Board();
        GameState loadedState = new GameState();
        FenParser.parse(fen, loadedBoard, loadedState);
        board = loadedBoard;
        state = loadedState;
        history.clear();
        validator.updateGame(board, state);
        updateGameStatus();
    }

    public long positionKey() {
        long key = 0L;

        for (int square = 0; square < 64; square++) {
            Piece piece = board.getPiece(square);
            if (piece != null) {
                key ^= PIECE_KEYS[piece.color().ordinal()][piece.type().ordinal()][square];
            }
        }

        if (state.getNextColorMove() == Color.BLACK) {
            key ^= BLACK_TO_MOVE_KEY;
        }
        
        if (state.canWhiteCastleKingside()) {
            key ^= CASTLING_KEYS[0];
        }
        if (state.canWhiteCastleQueenside()) {
            key ^= CASTLING_KEYS[1];
        }
        if (state.canBlackCastleKingside()) {
            key ^= CASTLING_KEYS[2];
        }
        if (state.canBlackCastleQueenside()) {
            key ^= CASTLING_KEYS[3];
        }

        int enPassantSquare = state.getEnPassantPawnSquare();
        if (enPassantSquare >= 0) {
            key ^= EN_PASSANT_KEYS[enPassantSquare];
        }

        return key;
    }
}
