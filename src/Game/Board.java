package Game;

// a8 - 0;  h1 - 63

public class Board extends BitBoard {
    private static final long A_FILE = 0x0101010101010101L;
    private static final long H_FILE = 0x8080808080808080L;

    private static final long AB_FILE = 0x0303030303030303L;
    private static final long GH_FILE = 0xC0C0C0C0C0C0C0C0L;

    private static final PieceType[] PIECE_TYPES = PieceType.values();
    private static final long[] KNIGHT_ATTACKS = new long[64];

    static {
        for (int square = 0; square < 64; square++) {
            KNIGHT_ATTACKS[square] = knightAttacks(1L << (square ^ 56));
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
        long target = 1L << (square ^ 56);
        return isAttackedByPawn(target, byColor)
            || isAttackedByKnight(target, byColor)
            || isAttackedByKing(target, byColor)
            || isAttackedByRook(target, byColor)
            || isAttackedByBishop(target, byColor)
            || isAttackedByQueen(target, byColor);
    }

    private boolean isAttackedByPawn(long target, Color byColor) {
        long pawns = pieces(byColor, PieceType.PAWN);
        if (pawns == 0) return false;

        long attacks = switch (byColor) {
            case WHITE -> ((pawns & ~A_FILE) << 7)
                        | ((pawns & ~H_FILE) << 9);
            case BLACK -> ((pawns & ~A_FILE) >>> 9)
                        | ((pawns & ~H_FILE) >>> 7);
        };

        return (attacks & target) != 0;
    }

    private boolean isAttackedByKnight(long target, Color byColor) {
        long knights = pieces(byColor, PieceType.KNIGHT);
        if (knights == 0) return false;

        return (knightAttacks(knights) & target) != 0;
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

    private boolean isAttackedByKing(long target, Color byColor) {
        return (kingAttacks(pieces(byColor, PieceType.KING)) & target) != 0;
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

    private boolean isAttackedByRook(long target, Color byColor) {
        long rooks = pieces(byColor, PieceType.ROOK);
        if (rooks == 0) return false;

        long occupiedSquares = occupied();
        return isAttackedAlongRay(target, rooks, occupiedSquares, 1, H_FILE)
            || isAttackedAlongRay(target, rooks, occupiedSquares, -1, A_FILE)
            || isAttackedAlongRay(target, rooks, occupiedSquares, 8, 0L)
            || isAttackedAlongRay(target, rooks, occupiedSquares, -8, 0L);
    }

    private boolean isAttackedByBishop(long target, Color byColor) {
        long bishops = pieces(byColor, PieceType.BISHOP);
        if (bishops == 0) return false;

        long occupiedSquares = occupied();
        return isAttackedAlongRay(target, bishops, occupiedSquares, 7, A_FILE)
            || isAttackedAlongRay(target, bishops, occupiedSquares, 9, H_FILE)
            || isAttackedAlongRay(target, bishops, occupiedSquares, -7, H_FILE)   
            || isAttackedAlongRay(target, bishops, occupiedSquares, -9, A_FILE);
    }

    private boolean isAttackedByQueen(long target, Color byColor) {
        long queen = pieces(byColor, PieceType.QUEEN);
        if (queen == 0) return false;

        long occupiedSquares = occupied();
        return isAttackedAlongRay(target, queen, occupiedSquares, 7, A_FILE)
            || isAttackedAlongRay(target, queen, occupiedSquares, 9, H_FILE)
            || isAttackedAlongRay(target, queen, occupiedSquares, -7, H_FILE)   
            || isAttackedAlongRay(target, queen, occupiedSquares, -9, A_FILE)
            || isAttackedAlongRay(target, queen, occupiedSquares, 1, H_FILE)
            || isAttackedAlongRay(target, queen, occupiedSquares, -1, A_FILE)
            || isAttackedAlongRay(target, queen, occupiedSquares, 8, 0L)
            || isAttackedAlongRay(target, queen, occupiedSquares, -8, 0L);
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

    private static boolean isAttackedAlongRay(long target, long attackers, long occupiedSquares, int shift, long edgeFile) {
        long square = target;
        while (square != 0 && (square & edgeFile) == 0) {
            square = shift > 0 ? square << shift : square >>> -shift;
            if ((square & occupiedSquares) != 0) {
                return (square & attackers) != 0;
            }
        }
        return false;
    }
}
