package Game;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class MoveValidatorTest {

    private int sq(char file, int rank) {
        int col = file - 'a';
        int row = 8 - rank;
        return row * 8 + col;
    }

    private void clearBoard(Board board) {
        for (int i = 0; i < 64; i++) {
            board.setPiece(i, null);
        }
    }

    private MoveValidator validatorWithKings(Board board, GameState state) {
        if (board.getPiece(sq('e', 1)) == null) {
            board.setPiece(sq('e', 1), new Piece(PieceType.KING, Color.WHITE));
        }
        if (board.getPiece(sq('e', 8)) == null) {
            board.setPiece(sq('e', 8), new Piece(PieceType.KING, Color.BLACK));
        }
        return new MoveValidator(board, state);
    }

    @Test
    void moveRejectedWhenSourceSquareIsEmpty() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('a', 2), sq('a', 3)));
    }

    @Test
    void moveRejectedWhenMovingOpponentsPiece() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('b', 8), new Piece(PieceType.KNIGHT, Color.BLACK));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('b', 8), sq('a', 6)));
    }

    @Test
    void moveRejectedWhenDestinationHasOwnPiece() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('a', 1), new Piece(PieceType.ROOK, Color.WHITE));
        board.setPiece(sq('a', 2), new Piece(PieceType.PAWN, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('a', 1), sq('a', 2)));
    }

    @Test
    void pawnCannotMoveForwardIntoOccupiedSquare() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('e', 2), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(sq('e', 3), new Piece(PieceType.KNIGHT, Color.BLACK));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('e', 2), sq('e', 3)));
    }

    @Test
    void pawnCanMoveTwoSquaresFromStartingRank() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('e', 2), new Piece(PieceType.PAWN, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertTrue(validator.isMoveLegal(sq('e', 2), sq('e', 4)));
    }

    @Test
    void pawnCannotMoveTwoSquaresFromNonStartingRank() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('e', 3), new Piece(PieceType.PAWN, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('e', 3), sq('e', 5)));
    }

    @Test
    void pawnCannotMoveTwoSquaresWhenIntermediateSquareBlocked() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('e', 2), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(sq('e', 3), new Piece(PieceType.BISHOP, Color.BLACK));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('e', 2), sq('e', 4)));
    }

    @Test
    void pawnCannotCaptureStraightForward() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('d', 4), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(sq('d', 5), new Piece(PieceType.ROOK, Color.BLACK));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('d', 4), sq('d', 5)));
    }

    @Test
    void pawnCanCaptureDiagonally() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('e', 4), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(sq('d', 5), new Piece(PieceType.KNIGHT, Color.BLACK));
        MoveValidator validator = validatorWithKings(board, state);

        assertTrue(validator.isMoveLegal(sq('e', 4), sq('d', 5)));
    }

    @Test
    void pawnPromotionAdvanceMoveIsLegal() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();

        board.setPiece(sq('h', 1), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(sq('a', 8), new Piece(PieceType.KING, Color.BLACK));
        board.setPiece(sq('e', 7), new Piece(PieceType.PAWN, Color.WHITE));

        MoveValidator validator = new MoveValidator(board, state);
        assertTrue(validator.isMoveLegal(sq('e', 7), sq('e', 8)));
    }

    @Test
    void pawnPromotionCaptureMoveIsLegal() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();

        board.setPiece(sq('h', 1), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(sq('a', 8), new Piece(PieceType.KING, Color.BLACK));
        board.setPiece(sq('g', 7), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(sq('h', 8), new Piece(PieceType.ROOK, Color.BLACK));

        MoveValidator validator = new MoveValidator(board, state);
        assertTrue(validator.isMoveLegal(sq('g', 7), sq('h', 8)));
    }

    @Test
    void knightCanJumpOverPieces() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('b', 1), new Piece(PieceType.KNIGHT, Color.WHITE));
        board.setPiece(sq('a', 2), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(sq('b', 2), new Piece(PieceType.PAWN, Color.WHITE));
        board.setPiece(sq('c', 2), new Piece(PieceType.PAWN, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertTrue(validator.isMoveLegal(sq('b', 1), sq('c', 3)));
    }

    @Test
    void knightCannotCaptureOwnPiece() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('b', 1), new Piece(PieceType.KNIGHT, Color.WHITE));
        board.setPiece(sq('c', 3), new Piece(PieceType.BISHOP, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('b', 1), sq('c', 3)));
    }

    @Test
    void bishopMovementBlockedByPieceOnDiagonal() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('c', 1), new Piece(PieceType.BISHOP, Color.WHITE));
        board.setPiece(sq('d', 2), new Piece(PieceType.PAWN, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('c', 1), sq('e', 3)));
    }

    @Test
    void rookMovementBlockedByPieceOnFile() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('a', 1), new Piece(PieceType.ROOK, Color.WHITE));
        board.setPiece(sq('a', 2), new Piece(PieceType.PAWN, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertFalse(validator.isMoveLegal(sq('a', 1), sq('a', 4)));
    }

    @Test
    void queenMovesLikeRookAndBishop() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();
        board.setPiece(sq('d', 4), new Piece(PieceType.QUEEN, Color.WHITE));
        MoveValidator validator = validatorWithKings(board, state);

        assertTrue(validator.isMoveLegal(sq('d', 4), sq('d', 7)));
        assertTrue(validator.isMoveLegal(sq('d', 4), sq('g', 7)));
    }

    @Test
    void kingCannotMoveIntoCheck() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();

        board.setPiece(sq('e', 1), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(sq('a', 8), new Piece(PieceType.KING, Color.BLACK));
        board.setPiece(sq('e', 8), new Piece(PieceType.ROOK, Color.BLACK));

        MoveValidator validator = new MoveValidator(board, state);
        assertFalse(validator.isMoveLegal(sq('e', 1), sq('e', 2)));
    }

    @Test
    void kingCanCaptureAttackerWhenDestinationIsSafe() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();

        board.setPiece(sq('e', 4), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(sq('a', 8), new Piece(PieceType.KING, Color.BLACK));
        board.setPiece(sq('d', 5), new Piece(PieceType.BISHOP, Color.BLACK));

        MoveValidator validator = new MoveValidator(board, state);
        assertTrue(validator.isMoveLegal(sq('e', 4), sq('d', 5)));
    }

    @Test
    void legalMoveThatGivesCheckIsAllowed() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();

        board.setPiece(sq('a', 1), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(sq('e', 8), new Piece(PieceType.KING, Color.BLACK));
        board.setPiece(sq('e', 1), new Piece(PieceType.ROOK, Color.WHITE));

        MoveValidator validator = new MoveValidator(board, state);
        assertTrue(validator.isMoveLegal(sq('e', 1), sq('e', 7)));
    }

    @Test
    void moveThatLeavesOwnKingInCheckIsRejected() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();

        board.setPiece(sq('e', 1), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(sq('e', 2), new Piece(PieceType.ROOK, Color.WHITE));
        board.setPiece(sq('e', 8), new Piece(PieceType.ROOK, Color.BLACK));
        board.setPiece(sq('a', 8), new Piece(PieceType.KING, Color.BLACK));

        MoveValidator validator = new MoveValidator(board, state);
        assertFalse(validator.isMoveLegal(sq('e', 2), sq('f', 2)));
    }

    @Test
    void pinnedPieceCannotMoveOffPinLine() {
        Board board = new Board();
        clearBoard(board);
        GameState state = new GameState();

        board.setPiece(sq('e', 1), new Piece(PieceType.KING, Color.WHITE));
        board.setPiece(sq('e', 2), new Piece(PieceType.BISHOP, Color.WHITE));
        board.setPiece(sq('e', 8), new Piece(PieceType.ROOK, Color.BLACK));
        board.setPiece(sq('a', 8), new Piece(PieceType.KING, Color.BLACK));

        MoveValidator validator = new MoveValidator(board, state);
        assertFalse(validator.isMoveLegal(sq('e', 2), sq('f', 3)));
    }
}
