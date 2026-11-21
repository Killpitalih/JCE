package Engine;

import Game.Board;
import Game.Color;
import Game.Piece;
import Game.PieceType;
// maybe sense to create separate class for pawns
public class Evaluator {
    private static final int[] PASSED_PAWN_BONUS = {
        0, 0, 5, 10, 20, 35, 60, 0
    };
    private static final int[][] BISHOP_DIRECTIONS = {
        {-1, -1}, {-1, 1},
        { 1, -1}, { 1, 1}
    };
    
    private static final int[][] ROOK_DIRECTIONS = {
        {-1, 0}, {1, 0},
        {0, -1}, {0, 1}
    };
    
    private static final int[][] QUEEN_DIRECTIONS = {
        {-1, -1}, {-1, 1},
        { 1, -1}, { 1, 1},
        {-1, 0}, {1, 0},
        {0, -1}, {0, 1}
    };
    private static final int[][] KNIGHT_DIRECTIONS = {
        {-2, -1}, {-2, 1},
        {-1, -2}, {-1, 2},
        { 1, -2}, { 1, 2},
        { 2, -1}, { 2, 1}
    };

    static public int evaluate(Board board) {
        int materialScore = evaluateMaterial(board);
        int[] whitePawns = countPawnsByFile(board, Color.WHITE);
        int[] blackPawns = countPawnsByFile(board, Color.BLACK);
        int pawnStructureScore = evaluatePawnFiles(whitePawns) - evaluatePawnFiles(blackPawns);

        materialScore += pawnStructureScore;
        return materialScore;
    }

    static private int evaluateMaterial(Board board) {
        int score = 0;
        int gamePhase = getGamePhase(board);

        for (int i = 0; i < 64; i++) {
            Piece piece = board.getPiece(i);

            if (piece == null) {
                continue;
            }

            int materialValue = switch (piece.type()) {
                case PAWN -> 100;
                case KNIGHT -> 320;
                case BISHOP -> 330;
                case ROOK -> 500;
                case QUEEN -> 900;
                case KING -> 0;
            };

            int positionalValue =
                PieceSquareTables.getPositionValue(piece, i, gamePhase);

            int totalValue = materialValue + positionalValue;
            totalValue += evaluateMobility(board, piece, i);

            if (piece.type() == PieceType.ROOK) {
                totalValue += evaluateRookFile(board, piece, i);
            }
            else if (piece.type() == PieceType.PAWN && isPassedPawn(board, piece, i)) {
                int row = i / 8;
                int ownRank = piece.color() == Color.WHITE ? 7 - row : row;
                totalValue += PASSED_PAWN_BONUS[ownRank];
            }
            else if (piece.type() == PieceType.KING) {
                totalValue += evaluateKingSafety(board, piece, i, gamePhase);
            }

            score += piece.color() == Color.WHITE
                ? totalValue
                : -totalValue;
        }

        return score;
    }

    private static int getGamePhase(Board board) {
        int phase = 0;
    
        for (int i = 0; i < 64; i++) {
            Piece piece = board.getPiece(i);
    
            if (piece == null) {
                continue;
            }
    
            phase += switch (piece.type()) {
                case KNIGHT, BISHOP -> 1;
                case ROOK -> 2;
                case QUEEN -> 4;
                default -> 0;
            };
        }
    
        return Math.min(phase, 24);
    }

    private static int evaluateRookFile(Board board, Piece rook, int square) {
        int file = square % 8;
    
        boolean friendlyPawn = false;
        boolean enemyPawn = false;
    
        for (int rank = 0; rank < 8; rank++) {
            int index = rank * 8 + file;
    
            Piece piece = board.getPiece(index);
    
            if (piece == null || piece.type() != PieceType.PAWN) {
                continue;
            }
    
            if (piece.color() == rook.color()) {
                friendlyPawn = true;
            } else {
                enemyPawn = true;
            }
        }
    
        if (friendlyPawn) return 0;
        if (enemyPawn) return 10;
        return 20;
    }

    private static int[] countPawnsByFile(Board board, Color color) {
        int[] counts = new int[8];
    
        for (int square = 0; square < 64; square++) {
            Piece piece = board.getPiece(square);
    
            if (piece != null
                    && piece.type() == PieceType.PAWN
                    && piece.color() == color) {
    
                counts[square % 8]++;
            }
        }
    
        return counts;
    }

    private static int evaluatePawnFiles(int[] counts) {
        int score = 0;
    
        for (int file = 0; file < 8; file++) {
            int count = counts[file];
            if (count > 1) {
                score -= 15 * (count - 1);
            }
            boolean leftPawn = file > 0 && counts[file - 1] > 0;
            boolean rightPawn = file < 7 && counts[file + 1] > 0;
            if (!leftPawn && !rightPawn && count > 0) {
                score -= 10;
            }
        }
    
        return score;
    }

    private static boolean isPassedPawn(Board board, Piece pawn, int square) {
        int row = square / 8;
        int file = square % 8;
    
        int direction = pawn.color() == Color.WHITE ? -1 : 1;
    
        for (int r = row + direction; r >= 0 && r < 8; r += direction) {
            for (int f = Math.max(0, file - 1);
                 f <= Math.min(7, file + 1);
                 f++) {
    
                Piece other = board.getPiece(r * 8 + f);
    
                if (other != null
                        && other.type() == PieceType.PAWN
                        && other.color() != pawn.color()) {
                    return false;
                }
            }
        }
    
        return true;
    }

    private static int evaluateMobility( Board board, Piece piece, int square) {
        int[][] directions;
        int bonusPerSquare;
    
        switch (piece.type()) {
            case BISHOP -> {
                directions = BISHOP_DIRECTIONS;
                bonusPerSquare = 3;
            }
            case ROOK -> {
                directions = ROOK_DIRECTIONS;
                bonusPerSquare = 2;
            }
            case QUEEN -> {
                directions = QUEEN_DIRECTIONS;
                bonusPerSquare = 1;
            }
            case KNIGHT -> {
                return evaluateKnightMobility(board, piece, square);
            }
            default -> {
                return 0;
            }
        }
    
        int row = square / 8;
        int col = square % 8;
        int mobility = 0;
    
        for (int[] direction : directions) {
            int r = row + direction[0];
            int c = col + direction[1];
    
            while (r >= 0 && r < 8 && c >= 0 && c < 8) {
                Piece target = board.getPiece(r * 8 + c);
    
                // Friendly pieces block movement
                if (target != null && target.color() == piece.color()) {
                    break;
                }
    
                // Empty squares and enemy captures count
                mobility++;
    
                // Cannot move beyond a captured piece
                if (target != null) {
                    break;
                }
    
                r += direction[0];
                c += direction[1];
            }
        }
    
        return mobility * bonusPerSquare;
    }

    private static int evaluateKnightMobility( Board board, Piece knight, int square) {
        int row = square / 8;
        int col = square % 8;
        int mobility = 0;
    
        for (int[] direction : KNIGHT_DIRECTIONS) {
            int r = row + direction[0];
            int c = col + direction[1];
    
            // Outside the board
            if (r < 0 || r >= 8 || c < 0 || c >= 8) {
                continue;
            }
    
            Piece target = board.getPiece(r * 8 + c);
    
            // Empty square or enemy piece
            if (target == null || target.color() != knight.color()) {
                mobility++;
            }
        }
    
        return mobility * 3;
    }

    private static int evaluateKingSafety( Board board, Piece king, int square, int phase) {
        if (phase == 0) return 0;
    
        int row = square / 8;
        int file = square % 8;
    
        int direction = king.color() == Color.WHITE ? -1 : 1;
        int homeRow = king.color() == Color.WHITE ? 7 : 0;
    
        // First version: evaluate kings near their home rank.
        if (Math.abs(row - homeRow) > 1) return 0;
    
        // Only evaluate kingside or queenside pawn shields.
        if (file > 2 && file < 5) return 0;
    
        int score = 0;
    
        for (int f = Math.max(0, file - 1);
             f <= Math.min(7, file + 1);
             f++) {
    
            if (isFriendlyPawn(board, row + direction, f, king.color())) {
                score += 10;
            } else if (isFriendlyPawn(
                    board, row + 2 * direction, f, king.color())) {
                score += 4;
            } else {
                score -= 8;
            }
        }
    
        return score * phase / 24;
    }

    private static boolean isFriendlyPawn( Board board, int row, int file, Color color) {
        if (row < 0 || row >= 8 || file < 0 || file >= 8) {
            return false;
        }
    
        Piece piece = board.getPiece(row * 8 + file);
    
        return piece != null
            && piece.type() == PieceType.PAWN
            && piece.color() == color;
    }
}

/*
 * Piece mobility: How many useful squares can a piece move to?
 * Open files: Reward rooks on files without pawns.
 * Pawn structure: Detect isolated, doubled, and passed pawns.
 * King safety: Evaluate threats and the protection around each king.  
 * Check whether move would destroy castling rights or expose the king to checks.
*/

/*
Current focus - Evaluation

Material + PST → Open files → Pawn structure → Mobility → King safety

Next search improvements - After evaluation

Quiescence search → Move ordering → Transposition table → Time management
*/
