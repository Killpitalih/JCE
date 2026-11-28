package Engine;

import Game.Board;
import Game.Color;
import Game.Move;
import Game.PieceType;

final class StaticExchange {
    private static final PieceType[] ATTACKER_ORDER = {
        PieceType.PAWN, PieceType.KNIGHT, PieceType.BISHOP,
        PieceType.ROOK, PieceType.QUEEN, PieceType.KING
    };

    private StaticExchange() {}

    static int evaluate(Board board, Move move, Color side, PieceType attacker, PieceType victim) {
        int target = move.to();
        long occupied = board.getOccupiedSquares() & ~squareBit(move.from()) & ~squareBit(target);
        if (board.getPieceType(target) == null) {
            // The captured pawn is on the moving pawn's rank.
            int capturedPawn = move.from() / 8 * 8 + target % 8;
            occupied &= ~squareBit(capturedPawn);
        }

        PieceType occupant = move.promotion() == null ? attacker : move.promotion();
        int gain = value(victim) + value(occupant) - value(attacker);
        return gain - recaptureGain(board, target, side.opposite(), occupied, occupant);
    }

    private static int recaptureGain(Board board, int target, Color side, long occupied, PieceType victim) {
        for (PieceType type : ATTACKER_ORDER) {
            long attackers = attackers(board, target, side, occupied, type);
            if (attackers == 0) continue;

            long remaining = occupied & ~Long.lowestOneBit(attackers);
            if (type == PieceType.KING) {
                return isDefended(board, target, side.opposite(), remaining) ? 0 : value(victim);
            }

            boolean promotes = type == PieceType.PAWN && (side == Color.WHITE ? target < 8 : target >= 56);
            PieceType occupant = promotes ? PieceType.QUEEN : type;
            int gain = value(victim) + value(occupant) - value(type);
            return Math.max(0, gain - recaptureGain(board, target, side.opposite(), remaining, occupant));
        }
        return 0;
    }

    private static boolean isDefended(Board board, int target, Color side, long occupied) {
        for (PieceType type : ATTACKER_ORDER) {
            if (attackers(board, target, side, occupied, type) != 0) return true;
        }
        return false;
    }

    private static long attackers(Board board, int target, Color side, long occupied, PieceType type) {
        long candidates = board.getPieces(side, type) & occupied;
        if (candidates == 0) return 0;

        // Trace from the target back to its attackers. Pawn direction is reversed.
        return candidates & board.attacksFrom(target, side.opposite(), type, occupied);
    }

    private static long squareBit(int square) {
        return 1L << (square ^ 56);
    }

    private static int value(PieceType type) {
        return switch (type) {
            case PAWN -> 100;
            case KNIGHT -> 320;
            case BISHOP -> 330;
            case ROOK -> 500;
            case QUEEN -> 900;
            case KING -> 20_000;
        };
    }
}
