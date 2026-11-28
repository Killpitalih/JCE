package Engine;

import Game.Board;
import Game.Color;
import Game.Piece;
import Game.PieceType;
// maybe sense to create separate class for pawns
public class Evaluator {
    private static final long A_FILE_MASK = 0x0101010101010101L;
    private static final int[] PASSED_PAWN_BONUS = {
        0, 0, 5, 10, 20, 35, 60, 0
    };
    private static final long[] WHITE_PASSED_PAWN_MASKS = buildPassedPawnMasks(-1);
    private static final long[] BLACK_PASSED_PAWN_MASKS = buildPassedPawnMasks(1);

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
        int phase = board.getGamePhase();
        return Math.min(phase, 24);
    }

    private static int evaluateRookFile(Board board, Piece rook, int square) {
        long fileMask = A_FILE_MASK << (square % 8);
        Color color = rook.color();
        if ((board.getPawns(color) & fileMask) != 0) return 0;
        if ((board.getPawns(color.opposite()) & fileMask) != 0) return 10;
        return 20;
    }

    private static int[] countPawnsByFile(Board board, Color color) {
        int[] counts = new int[8];
        long pawns = board.getPawns(color);
        for (int file = 0; file < counts.length; file++) {
            counts[file] = Long.bitCount(pawns & (A_FILE_MASK << file));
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
        Color color = pawn.color();
        long[] masks = color == Color.WHITE ? WHITE_PASSED_PAWN_MASKS : BLACK_PASSED_PAWN_MASKS;
        return (board.getPawns(color.opposite()) & masks[square]) == 0;
    }

    private static long[] buildPassedPawnMasks(int direction) {
        long[] masks = new long[64];
        for (int square = 0; square < masks.length; square++) {
            int file = square % 8;
            int firstFile = Math.max(0, file - 1);
            int lastFile = Math.min(7, file + 1);
            for (int row = square / 8 + direction; row >= 0 && row < 8; row += direction) {
                for (int f = firstFile; f <= lastFile; f++) {
                    masks[square] |= 1L << ((row * 8 + f) ^ 56);
                }
            }
        }
        return masks;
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

    private static final PieceType[] KING_ATTACKERS = {
        PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN
    };
    private static final int[] KING_ATTACK_WEIGHTS = { 4, 9, 9, 12, 20 };

    private static int evaluateKingSafety(Board board, Piece king, int square, int phase) {
        if (phase == 0) return 0;

        Color color = king.color();
        int row = square / 8;
        int file = square % 8;
        int direction = color == Color.WHITE ? -1 : 1;
        int homeRow = color == Color.WHITE ? 7 : 0;
        int shield = 0;
        int firstFile = Math.max(0, file - 1);
        int lastFile = Math.min(7, file + 1);

        if (Math.abs(row - homeRow) <= 1 && (file <= 2 || file >= 5)) {
            long friendlyPawns = board.getPawns(color);
            for (int f = firstFile; f <= lastFile; f++) {
                if (hasPawnAt(friendlyPawns, row + direction, f)) {
                    shield += 10;
                } else if (hasPawnAt(friendlyPawns, row + 2 * direction, f)) {
                    shield += 4;
                } else {
                    shield -= 8;
                }
            }
        }

        // Include the king's square, its neighbors, and the second rank in front.
        int firstRow = Math.max(0, row + (direction < 0 ? -2 : -1));
        int lastRow = Math.min(7, row + (direction > 0 ? 2 : 1));
        long zone = 0;
        long files = ((1L << (lastFile - firstFile + 1)) - 1) << firstFile;
        for (int r = firstRow; r <= lastRow; r++) {
            zone |= files << ((7 - r) * 8);
        }

        Color enemy = color.opposite();
        long attacked = 0;
        long attackedTwice = 0;
        int pressure = 0;
        int attackers = 0;
        for (int i = 0; i < KING_ATTACKERS.length; i++) {
            PieceType type = KING_ATTACKERS[i];
            long pieces = board.getPieces(enemy, type);
            while (pieces != 0) {
                int from = Long.numberOfTrailingZeros(pieces) ^ 56;
                pieces &= pieces - 1;
                long hits = board.attacksFrom(from, enemy, type) & zone;
                if (hits == 0) continue;

                attackers++;
                pressure += KING_ATTACK_WEIGHTS[i] * Long.bitCount(hits);
                attackedTwice |= attacked & hits;
                attacked |= hits;
            }
        }

        pressure = pressure * Math.min(attackers, 4) / 2;
        pressure += 12 * Long.bitCount(attackedTwice);
        return (shield - pressure) * phase / 24;
    }

    private static boolean hasPawnAt(long pawns, int row, int file) {
        if (row < 0 || row >= 8 || file < 0 || file >= 8) {
            return false;
        }
    
        int square = row * 8 + file;
        return (pawns & (1L << (square ^ 56))) != 0;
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
