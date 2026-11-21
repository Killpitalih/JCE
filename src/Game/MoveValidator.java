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
    private final PawnMoveGenerator pawnGenerator = new PawnMoveGenerator();
    private final KingMoveGenerator kingGenerator = new KingMoveGenerator();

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
        for (int i = 0; i < 64; i++) {
            Piece kingPiece = tempBoard.getPiece(i);
            if (kingPiece != null && kingPiece.color() == kingColor && kingPiece.type() == PieceType.KING) return i;
        }
        throw new IllegalStateException("King not found");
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
                boolean legal = isPromotion(new Move(from, to))
                    ? isMoveLegal(new Move(from, to, PieceType.QUEEN))
                    : isMoveLegal(new Move(from, to));
    
                if (legal) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Move> getAllLegalMoves() {
        List<Move> legalMoves = new java.util.ArrayList<>();
        for (int from = 0; from < 64; from++) {
            Piece piece = board.getPiece(from);
            if (piece == null || piece.color() != state.getNextColorMove()) continue; 
            MoveGenerator generator = generatorByType.get(piece.type());
            for (int to : generator.generateMoves(from, board, state)) {
                if (isPromotion(new Move(from, to))) {
                    Move queenPromotion = new Move(from, to, PieceType.QUEEN);
            
                    if (isMoveLegal(queenPromotion)) {
                        legalMoves.add(queenPromotion);
                        legalMoves.add(new Move(from, to, PieceType.ROOK));
                        legalMoves.add(new Move(from, to, PieceType.BISHOP));
                        legalMoves.add(new Move(from, to, PieceType.KNIGHT));
                    }
                } else {
                    Move move = new Move(from, to);
            
                    if (isMoveLegal(move)) {
                        legalMoves.add(move);
                    }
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
        Board temporatyBoard = new Board(board);
        MoveExecutor.applyMove(temporatyBoard, state, move);

        return isKingInCheck(temporatyBoard);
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
        for (int i = 0; i < 64; i++) {
            Piece attackingPiece = board.getPiece(i);
            if (attackingPiece != null && attackingPiece.color() == byColor) {
                List<Integer> moves;
                if (attackingPiece.type() == PieceType.PAWN) {
                    moves = this.pawnGenerator.generateCaptureMoves(i, board);
                }
                else if (attackingPiece.type() == PieceType.KING) {
                    moves = this.kingGenerator.generateOrdinaryMoves(i, board);
                }
                else {
                    MoveGenerator generator = generatorByType.get(attackingPiece.type());
                    moves = generator.generateMoves(i, board, state);
                }
                if (moves.contains(squareIndex)) return true;
            }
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
