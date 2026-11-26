package Game;

import java.util.List;
import java.util.Map;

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

    private final Map<PieceType, MoveGenerator> generatorByType = Map.of(
        PieceType.PAWN,   new PawnMoveGenerator(),
        PieceType.KNIGHT, new KnightMoveGenerator(),
        PieceType.BISHOP, new BishopMoveGenerator(),
        PieceType.ROOK,   new RookMoveGenerator(),
        PieceType.QUEEN,  new QueenMoveGenerator(),
        PieceType.KING,   new KingMoveGenerator()
    );

    public MoveValidator(Board board, GameState state) {
        this.board = board;
        this.state = state;
    }

    public void updateGame(Board board, GameState state) {
        this.board = board;
        this.state = state;
    }

    private int findKing(Color kingColor, Board tempBoard) {
        return tempBoard.getKingPosition(kingColor);
    }

    private boolean isLegalByPieceRights(Move move) {
        int from = move.from();
        int to = move.to();

        Piece piece = board.getPiece(from);

        MoveGenerator generator = generatorByType.get(piece.type());
        return generator.generateMoves(from, board, state).contains(to);
    }

    private boolean isPromotion(Move move) {
        int from = move.from();
        int to = move.to();

        Piece piece = board.getPiece(from);
    
        if (piece.type() != PieceType.PAWN) return false;
    
        return piece.color() == Color.WHITE
            ? to / 8 == 0
            : to / 8 == 7;
    }

    private boolean isCastlingPathSafe(Move move) {
        int from = move.from();
        int to = move.to();

        Color opponent = state.getNextColorMove().opposite();
        int step = Integer.signum(to - from);   // +1 or -1
    
        for (int i = from; ; i += step) {
            Board temp = new Board(board);
            if (i!=from) temp.move(from, i);
            if (isSquareAttacked(temp, i, opponent)) {
                return false;
            }
            if (i == to) break;                 // includes the destination
        }
        return true;
    }

    public boolean hasAnyLegalMoves() {
        for (int from = 0; from < 64; from++) {
            Piece piece = board.getPiece(from);
            if (piece == null || piece.color() != state.getNextColorMove()) continue; 
            MoveGenerator generator = generatorByType.get(piece.type());
            for (int to : generator.generateMoves(from, board, state)) {
                if (isMoveLegalForGeneratedMove(new Move(from, to))) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Move> getAllLegalMoves() {
        return collectLegalMoves(false);
    }

    public List<Move> getAllTacticalLegalMoves() {
        return collectLegalMoves(!isKingInCheck(board));
    }

    private List<Move> collectLegalMoves(boolean tacticalOnly) {
        List<Move> legalMoves = new java.util.ArrayList<>();
        for (int from = 0; from < 64; from++) {
            Piece piece = board.getPiece(from);
            if (piece == null || piece.color() != state.getNextColorMove()) continue;
            MoveGenerator generator = generatorByType.get(piece.type());
            for (int to : generator.generateMoves(from, board, state)) {
                Move move = new Move(from, to);
                boolean promotion = isPromotion(move);
                // A generated pawn move to another file is a capture, including en passant.
                boolean pawnCapture = piece.type() == PieceType.PAWN && from % 8 != to % 8;
                if (tacticalOnly && !promotion && !pawnCapture && board.getPiece(to) == null) continue;
                if (!isMoveLegalForGeneratedMove(move)) continue;

                if (promotion) {
                    legalMoves.add(new Move(from, to, PieceType.QUEEN));
                    legalMoves.add(new Move(from, to, PieceType.ROOK));
                    legalMoves.add(new Move(from, to, PieceType.BISHOP));
                    legalMoves.add(new Move(from, to, PieceType.KNIGHT));
                } else {
                    legalMoves.add(move);
                }
            }
        }
        return legalMoves;
    }

    public boolean isKingInCheck(Board board) {
        int kingPosition = findKing(state.getNextColorMove(), board);
        return isSquareAttacked(board, kingPosition, state.getNextColorMove().opposite());
    }

    private boolean isCheckAfterMove(Move move) { // Is check after move, or during castling - this perhaps will be in separate function/class
        Piece fromPiece = board.getPiece(move.from());
        Piece toPiece = board.getPiece(move.to());
        try {
            MoveExecutor.applyMove(board, state, move);
            return isKingInCheck(board);
        }
        finally {
            restoreMove(move, state.getEnPassantPawnSquare(), fromPiece, toPiece);
        }

    }

    private void restoreMove(Move move, int enPassantPawnSquare, Piece fromPiece, Piece toPiece) {
        board.setPiece(move.from(), fromPiece);
        board.setPiece(move.to(), toPiece);

        if (enPassantPawnSquare != -1) {
            board.setPiece(enPassantPawnSquare, new Piece(PieceType.PAWN, fromPiece.color().opposite()));
        }
    }

    private boolean validateBasicConditions(Move move) { // condition for every piece, doesn depend on a piece
        int from = move.from();
        int to = move.to();

        if (!Board.validOutOfBounce(from, to)) return false;
        if (board.getPiece(from) == null) return false;
        if (board.getPiece(to) != null && board.getPiece(to).type() == PieceType.KING) return false;
        if (state.getNextColorMove() != board.getPiece(from).color()) return false;
        if (board.getPiece(to) != null && board.getPiece(from).color() == board.getPiece(to).color()) return false;

        return true;
    }

    private boolean isSquareAttacked(Board board, int squareIndex, Color byColor) {
        return board.isSquareAttacked(squareIndex, byColor);
    }

    private boolean isMoveLegalForGeneratedMove(Move move) {
        Piece captured = board.getPiece(move.to());
        if (captured != null && captured.type() == PieceType.KING) return false;
        
        if (MoveExecutor.isCastling(board, move)) {
            return isCastlingPathSafe(move);
        }
        else if (!isCheckAfterMove(move)) {
            return true;
        }
        return false;

    }

    public boolean isMoveLegal(Move move) {
        if (move.promotion() != null) {
            return isMoveLegalPromotion(move);
        }

        if (!validateBasicConditions(move) || !isLegalByPieceRights(move) || isPromotion(move)) return false;
        if (MoveExecutor.isCastling(board, move)) {
            return isCastlingPathSafe(move);
        }
        else if (!isCheckAfterMove(move)) {
            return true;
        }
        return false;
    }

    private boolean isMoveLegalPromotion(Move move) {
        PieceType promotionType = move.promotion();
        
        if (!validateBasicConditions(move) || !isLegalByPieceRights(move)) return false;
        if (!isPromotion(move)) return false;
        if (promotionType == null) return false;

        if (promotionType != PieceType.QUEEN
                && promotionType != PieceType.ROOK
                && promotionType != PieceType.BISHOP
                && promotionType != PieceType.KNIGHT) {
            return false;
        }
        if (!isCheckAfterMove(move)) return true;
        return false;
    }
}
