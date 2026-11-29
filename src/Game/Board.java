package Game;

// a8 - 0;  h1 - 63

public class Board extends BitBoard {
    private static final long A_FILE = 0x0101010101010101L;
    private static final long H_FILE = 0x8080808080808080L;

    private static final long AB_FILE = 0x0303030303030303L;
    private static final long GH_FILE = 0xC0C0C0C0C0C0C0C0L;

    private static final PieceType[] PIECE_TYPES = PieceType.values();

    private static final long[] KNIGHT_ATTACKS = new long[64];
    private static final long[][] PAWN_ATTACKS = new long[2][64]; // color: 0-black, 1-white. square
    private static final long[][] PAWN_STRAIGHT_MOVES = new long[2][64];
    private static final long[] KING_MOVES = new long[64];

    private static final long[][] ROOK_MOVES_RANK = new long[64][256];
    private static final long[][] ROOK_MOVES_FILE = new long[64][256];

    private static final long[][] BISHOP_MOVES_LEFTBOTTOM_RIGHTTOP = new long[64][256];
    private static final long[][] BISHOP_MOVES_LEFTTOP_RIGHTBOTTOM = new long[64][256];
    private static final long[] BISHOP_LEFTTOP_RIGHTBOTTOM_MASKS = new long[64];
    private static final long[] BISHOP_LEFTBOTTOM_RIGHTTOP_MASKS = new long[64];
 
    static {
        for (int square = 0; square < 64; square++) {
            long squareMask = square ^ 56;
            long source = 1L << squareMask;

            KNIGHT_ATTACKS[square] = knightAttacks(source);

            KING_MOVES[square] = kingAttacks(source);


            PAWN_ATTACKS[0][square] = pawnAttacks(source, Color.BLACK);
            PAWN_ATTACKS[1][square] = pawnAttacks(source, Color.WHITE);

            PAWN_STRAIGHT_MOVES[0][square] = (source) >>> 8;
            PAWN_STRAIGHT_MOVES[1][square] = (source) << 8;

            int rankOffset = (square ^ 56) & ~7;
            int file = square & 7;

            for (int blocker = 0; blocker < 256; blocker++) {
                long rankBlockers = (long) blocker << rankOffset;
                long fileBlockers = 0L;
                ROOK_MOVES_RANK[square][blocker] = rayAttacks(source, rankBlockers, 1, H_FILE) | rayAttacks(source, rankBlockers, -1, A_FILE);
                for (int rank = 0; rank < 8; rank++) {
                    long bit = (blocker >>> rank) & 1L;
                    fileBlockers |= bit << (rank * 8 + file);
                }
                ROOK_MOVES_FILE[square][blocker] = rayAttacks(source, fileBlockers, 8, 0L) | rayAttacks(source, fileBlockers, -8, 0L);
            }

            long leftTopRightBottomMask = rayAttacks(source, 0L, 7, A_FILE) | rayAttacks(source, 0L, -7, H_FILE);
            long leftBottomRightTopMask = rayAttacks(source, 0L, 9, H_FILE) | rayAttacks(source, 0L, -9, A_FILE);
            BISHOP_LEFTTOP_RIGHTBOTTOM_MASKS[square] = leftTopRightBottomMask;
            BISHOP_LEFTBOTTOM_RIGHTTOP_MASKS[square] = leftBottomRightTopMask;
            for (int pattern = 0; pattern < 1 << Long.bitCount(leftTopRightBottomMask); pattern++) {
                long blockers = Long.expand(pattern, leftTopRightBottomMask);
                BISHOP_MOVES_LEFTTOP_RIGHTBOTTOM[square][pattern] =
                    rayAttacks(source, blockers, 7, A_FILE) | rayAttacks(source, blockers, -7, H_FILE);
            }
            for (int pattern = 0; pattern < 1 << Long.bitCount(leftBottomRightTopMask); pattern++) {
                long blockers = Long.expand(pattern, leftBottomRightTopMask);
                BISHOP_MOVES_LEFTBOTTOM_RIGHTTOP[square][pattern] =
                    rayAttacks(source, blockers, 9, H_FILE) | rayAttacks(source, blockers, -9, A_FILE);
            }
        }
    }

    public Board() {
        super();
    }

    public Board(Board previous) {
        super(previous);
    }

    public boolean isSquareAttacked(int square, Color byColor) {
        if (!validOutOfBounce(square)) return false;
        return isAttackedByPawn(square, byColor)
            || isAttackedByKnight(square, byColor)
            || isAttackedByKing(square, byColor)
            || isAttackedByRook(square, byColor)
            || isAttackedByBishop(square, byColor)
            || isAttackedByQueen(square, byColor);
    }

    private boolean isAttackedByPawn(int target, Color byColor) {
        long pawns = getPawns(byColor);
        if (pawns == 0) return false;

        //long attacks = pawnAttacks(pawns, byColor);
        long possibleOrigins = PAWN_ATTACKS[byColor == Color.WHITE ? 0 : 1][target];
        return (possibleOrigins & getPawns(byColor)) != 0L;
    }

    public long pawnDestinations(int square, Color color) {
        long moves = 0L;
        if (!validOutOfBounce(square)) return 0;
        long occupiedByEnemies = occupied(color.opposite());

        moves |= PAWN_ATTACKS[color == Color.WHITE ? 1 : 0][square] & occupiedByEnemies;
        long empty = ~occupied();
        long singlePush = PAWN_STRAIGHT_MOVES[color == Color.WHITE ? 1 : 0][square] & empty;
        moves |= singlePush;

        int startRank = color == Color.WHITE ? 6 : 1;
        if (square / 8 == startRank) {
            long doublePush = color == Color.WHITE ? singlePush << 8 : singlePush >>> 8;
            moves |= doublePush & empty;
        }

        return moves;
    }

    private static long pawnAttacks(long pawns, Color byColor) {
        return switch (byColor) {
            case WHITE -> ((pawns & ~A_FILE) << 7)  | ((pawns & ~H_FILE) << 9);
            case BLACK -> ((pawns & ~A_FILE) >>> 9) | ((pawns & ~H_FILE) >>> 7);
        };
    }

    private boolean isAttackedByKnight(int target, Color byColor) {
        long knights = pieces(byColor, PieceType.KNIGHT);
        if (knights == 0) return false;

        long possibleOrigins = KNIGHT_ATTACKS[target];
        return (possibleOrigins & pieces(byColor, PieceType.KNIGHT)) != 0L;
    }

    public long knightDestinations(int square, Color color) {
        if (!validOutOfBounce(square)) return 0;
        long friendly = 0;
        for (PieceType type : PIECE_TYPES) {
            friendly |= pieces(color, type);
        }
        return KNIGHT_ATTACKS[square] & ~friendly;
    }

    private static long knightAttacks(long knights) {
        return ((knights & ~A_FILE) << 15)
             | ((knights & ~H_FILE) << 17)
             | ((knights & ~AB_FILE) << 6)
             | ((knights & ~GH_FILE) << 10)
             | ((knights & ~A_FILE) >>> 17)
             | ((knights & ~H_FILE) >>> 15)
             | ((knights & ~AB_FILE) >>> 10)
             | ((knights & ~GH_FILE) >>> 6);
    }

    private boolean isAttackedByKing(int target, Color byColor) {
        long possibleOrigins = KING_MOVES[target];
        return (possibleOrigins & pieces(byColor, PieceType.KING)) != 0L;
    }

    public long kingDestinations(int square, Color color) {
        if (!validOutOfBounce(square)) return 0;
        long occupiedTeams = occupied(color);
        return KING_MOVES[square] & ~occupiedTeams;
    }

    private static long kingAttacks(long king) {
        return ((king & ~H_FILE) << 9)
                     | ((king & ~H_FILE) << 1)
                     | ((king & ~H_FILE) >>> 7)
                     | ((king & ~A_FILE) << 7)
                     | ((king & ~A_FILE) >>> 1)
                     | ((king & ~A_FILE) >>> 9)
                     | (king << 8)
                     | (king >>> 8);
    }

    private boolean isAttackedByRook(int square, Color byColor) {
        long rooks = pieces(byColor, PieceType.ROOK);
        if (rooks == 0) return false;

        return (rookAttacks(square, occupied()) & rooks) != 0L;
    }

    public long rookDestinations(int square, Color color) {
        if (!validOutOfBounce(square)) return 0L;

        return rookAttacks(square, occupied()) & ~occupied(color);
    }

    private static long rookAttacks(int square, long occupiedSquares) {
        int rankOffset = (square ^ 56) & ~7;
        int rankPattern = (int) ((occupiedSquares >>> rankOffset) & 0xFFL);
        long fileMask = A_FILE << (square & 7);
        int filePattern = (int) Long.compress(occupiedSquares, fileMask);

        return ROOK_MOVES_RANK[square][rankPattern]
            | ROOK_MOVES_FILE[square][filePattern];
    }

    private boolean isAttackedByBishop(int square, Color byColor) {
        long bishops = pieces(byColor, PieceType.BISHOP);
        if (bishops == 0) return false;

        return (bishopAttacks(square, occupied()) & bishops) != 0L;
    }

    public long bishopDestinations(int square, Color color) {
        if (!validOutOfBounce(square)) return 0L;
        return bishopAttacks(square, occupied()) & ~occupied(color);
    }

    private static long bishopAttacks(int square, long occupiedSquares) {
        int leftTopRightBottom = (int) Long.compress(occupiedSquares, BISHOP_LEFTTOP_RIGHTBOTTOM_MASKS[square]);
        int leftBottomRightTop = (int) Long.compress(occupiedSquares, BISHOP_LEFTBOTTOM_RIGHTTOP_MASKS[square]);
        return BISHOP_MOVES_LEFTTOP_RIGHTBOTTOM[square][leftTopRightBottom]
            | BISHOP_MOVES_LEFTBOTTOM_RIGHTTOP[square][leftBottomRightTop];
    }

    private boolean isAttackedByQueen(int square, Color byColor) {
        long queens = pieces(byColor, PieceType.QUEEN);
        if (queens == 0L) return false;

        long occupiedSquares = occupied();
        return (rookAttacks(square, occupiedSquares) & queens) != 0L
            || (bishopAttacks(square, occupiedSquares) & queens) != 0L;
    }

    public long queenDestinations(int square, Color color) {
        if (!validOutOfBounce(square)) return 0L;
        return rookDestinations(square, color) | bishopDestinations(square, color);
    }

    // Takes a board index (a8 = 0) and returns a bitboard (a1 = bit 0).
    // Sliding attacks include the first occupied square in each direction.
    public long attacksFrom(int square, Color color, PieceType type) {
        return attacksFrom(square, color, type, occupied());
    }

    public long attacksFrom(int square, Color color, PieceType type, long blockers) {
        long source = 1L << (square ^ 56);
        if (type == PieceType.KNIGHT) {
            return KNIGHT_ATTACKS[square];
        }
        if (type == PieceType.PAWN) {
            return color == Color.WHITE
                ? ((source & ~A_FILE) << 7) | ((source & ~H_FILE) << 9)
                : ((source & ~A_FILE) >>> 9) | ((source & ~H_FILE) >>> 7);
        }

        if (type == PieceType.KING) {
            return kingAttacks(source);
        }

        long attacks = 0;
        if (type == PieceType.ROOK || type == PieceType.QUEEN) {
            attacks |= rayAttacks(source, blockers, 1, H_FILE)
                | rayAttacks(source, blockers, -1, A_FILE)
                | rayAttacks(source, blockers, 8, 0L)
                | rayAttacks(source, blockers, -8, 0L);
        }
        if (type == PieceType.BISHOP || type == PieceType.QUEEN) {
            attacks |= rayAttacks(source, blockers, 7, A_FILE)
                | rayAttacks(source, blockers, 9, H_FILE)
                | rayAttacks(source, blockers, -7, H_FILE)
                | rayAttacks(source, blockers, -9, A_FILE);
        }
        return attacks;
    }

    public long getOccupiedSquares() {
        return occupied();
    }

    public long getPieces(Color color, PieceType type) {
        return pieces(color, type);
    }

    private static long rayAttacks(long square, long blockers, int shift, long edgeFile) {
        long attacks = 0;
        while (square != 0 && (square & edgeFile) == 0) {
            square = shift > 0 ? square << shift : square >>> -shift;
            attacks |= square;
            if ((square & blockers) != 0) break;
        }
        return attacks;
    }
}
// depth 10 - 5.4s
