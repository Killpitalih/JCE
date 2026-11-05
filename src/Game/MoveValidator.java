package Game;

import Game.PiecesMovesGenerator.BishopMoveGenerator;
import Game.PiecesMovesGenerator.KingMoveGenerator;
import Game.PiecesMovesGenerator.KnightMoveGenerator;
import Game.PiecesMovesGenerator.MoveGenerator;
import Game.PiecesMovesGenerator.PawnMoveGenerator;
import Game.PiecesMovesGenerator.QueenMoveGenerator;
import Game.PiecesMovesGenerator.RookMoveGenerator;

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

    private boolean isLegalByPieceRights(int from, int to) {
        Piece piece = board.getPiece(from);

        MoveGenerator generator = switch (piece.type()) {
            case PAWN -> new PawnMoveGenerator();
            case KNIGHT -> new KnightMoveGenerator();
            case BISHOP -> new BishopMoveGenerator();
            case ROOK -> new RookMoveGenerator();
            case QUEEN -> new QueenMoveGenerator();
            case KING -> new KingMoveGenerator();

            default -> throw new IllegalArgumentException("Unknown piece type: " + piece.type());
        };
        return generator.generateMoves(from, board, state).contains(to);
    }

    private boolean isCheckAfterMove() {
        return false; // TODO
    }

    private boolean validateBasicConditions(int from, int to) { // condition for every piece, doesn depend on a piece
        if (!Board.validOutOfBounce(from, to)) return false;
        if (board.getPiece(from) == null) return false;
        if (state.nextColorMove() == board.getPiece(from).color()) return false;
        if (board.getPiece(from).color() != board.getPiece(to).color()) return false;

        return true;
    }

    private boolean isSquareAttacked(Board board, int squareIndex, Color byColor) {
        // creat own class, that is not a small code. A hell of a lot thing to consider: Pawn forward move, King castle, Sqaures occupied by friendly pieces.
        return false; // TODO
    }

    public boolean isMoveLegal(int from, int to) {
        if (validateBasicConditions(from, to) && isLegalByPieceRights(from, to) && isCheckAfterMove()) return true;
        return false;
    }
}
