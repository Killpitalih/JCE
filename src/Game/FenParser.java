package Game;

public class FenParser {
    public static void parse(String fen, Board board, GameState state) {
        String[] parts = fen.trim().split("\\s+");
        if (parts.length != 6) {
            throw new IllegalArgumentException("FEN must contain six fields");
        }
        String[] ranks = parts[0].split("/", -1);

        switch (parts[1]) {
            case "w" -> { }
            case "b" -> state.switchTurn();
            default -> throw new IllegalArgumentException("Invalid FEN side to move");
        }

        if (!parts[2].matches("-|K?Q?k?q?")) {
            throw new IllegalArgumentException("Invalid FEN castling rights");
        }
        if (!parts[2].contains("K")) state.removeWhiteKingCastleRight();
        if (!parts[2].contains("Q")) state.removeWhiteQueenCastleRight();
        if (!parts[2].contains("k")) state.removeBlackKingCastleRight();
        if (!parts[2].contains("q")) state.removeBlackQueenCastleRight();

        if (!parts[3].equals("-")) {
            boolean whiteToMove = state.getNextColorMove() == Color.WHITE;
            if (!parts[3].matches(whiteToMove ? "[a-h]6" : "[a-h]3")) {
                throw new IllegalArgumentException("Invalid FEN en passant target");
            }
            int file = parts[3].charAt(0) - 'a';
            int rank = 8 - (parts[3].charAt(1) - '0');
            state.setEnPassantPawnSquare(rank * 8 + file + (whiteToMove ? 8 : -8));
        }

        if (!parts[4].matches("[0-9]+") || !parts[5].matches("0*[1-9][0-9]*")) {
            throw new IllegalArgumentException("Invalid FEN move counters");
        }

        if (ranks.length != 8) {
            throw new IllegalArgumentException("Invalid FEN: incorrect number of ranks");
        }

        for (int square = 0; square < 64; square++) {
            board.setPiece(square, null);
        }

        for (int row = 0; row < 8; row++) {
            int file = 0;
            for (char symbol : ranks[row].toCharArray()) {
                if (symbol >= '1' && symbol <= '8') {
                    file += symbol - '0';
                } else {
                    if (file >= 8) {
                        throw new IllegalArgumentException("Invalid FEN: too many files in rank " + (8 - row));
                    }

                    board.setPiece(row * 8 + file++, parsePiece(symbol));
                }
            }
            if (file != 8) {
                throw new IllegalArgumentException("Invalid FEN: expected eight squares in rank " + (8 - row));
            }
        }
        for (Color color : Color.values()) {
            if (Long.bitCount(board.pieces(color, PieceType.KING)) != 1) {
                throw new IllegalArgumentException("FEN must contain one king per side");
            }
        }
    }

    private static Piece parsePiece(char symbol) {
        Color color = Character.isUpperCase(symbol) ? Color.WHITE : Color.BLACK;
        PieceType type = switch (Character.toLowerCase(symbol)) {
            case 'p' -> PieceType.PAWN;
            case 'n' -> PieceType.KNIGHT;
            case 'b' -> PieceType.BISHOP;
            case 'r' -> PieceType.ROOK;
            case 'q' -> PieceType.QUEEN;
            case 'k' -> PieceType.KING;
            default -> throw new IllegalArgumentException("Invalid FEN: unknown piece symbol " + symbol);
        };
        return new Piece(type, color);
    }
}
