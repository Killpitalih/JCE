package Game;

public class BitBoard {
    private long blackPawns = 0L;
    private long blackKnights = 0L;
    private long blackBishops = 0L;
    private long blackRooks = 0L;
    private long blackQueens = 0L;
    private long blackKing = 0L;

    private long whitePawns = 0L;
    private long whiteKnights = 0L;
    private long whiteBishops = 0L;
    private long whiteRooks = 0L;
    private long whiteQueens = 0L;
    private long whiteKing = 0L;

    public BitBoard() {
        blackPawns =   0b00000000_11111111_00000000_00000000_00000000_00000000_00000000_00000000L;
        blackKnights = 0b01000010_00000000_00000000_00000000_00000000_00000000_00000000_00000000L;
        blackBishops = 0b00100100_00000000_00000000_00000000_00000000_00000000_00000000_00000000L;
        blackRooks =   0b10000001_00000000_00000000_00000000_00000000_00000000_00000000_00000000L;
        blackQueens =  0b00001000_00000000_00000000_00000000_00000000_00000000_00000000_00000000L;
        blackKing =    0b00010000_00000000_00000000_00000000_00000000_00000000_00000000_00000000L;

        whitePawns =   0b00000000_00000000_00000000_00000000_00000000_00000000_11111111_00000000L;
        whiteKnights = 0b00000000_00000000_00000000_00000000_00000000_00000000_00000000_01000010L;
        whiteBishops = 0b00000000_00000000_00000000_00000000_00000000_00000000_00000000_00100100L;
        whiteRooks =   0b00000000_00000000_00000000_00000000_00000000_00000000_00000000_10000001L;
        whiteQueens =  0b00000000_00000000_00000000_00000000_00000000_00000000_00000000_00001000L;
        whiteKing =    0b00000000_00000000_00000000_00000000_00000000_00000000_00000000_00010000L;
    }

    public BitBoard(BitBoard previous) {
        this.blackPawns = previous.blackPawns;
        this.blackKnights = previous.blackKnights;
        this.blackBishops = previous.blackBishops;
        this.blackRooks = previous.blackRooks;
        this.blackQueens = previous.blackQueens;
        this.blackKing = previous.blackKing;

        this.whitePawns = previous.whitePawns;
        this.whiteKnights = previous.whiteKnights;
        this.whiteBishops = previous.whiteBishops;
        this.whiteRooks = previous.whiteRooks;
        this.whiteQueens = previous.whiteQueens;
        this.whiteKing = previous.whiteKing;
    }

     public static boolean validOutOfBounce(int from, int to) {
        if (from < 0 || from >= 64 || to < 0 || to >= 64) {
            return false;
        }
        return true;
    }

    public static boolean validOutOfBounce(int squareIndex) {
        if(squareIndex < 0 || squareIndex >= 64) {
            return false;
        }
        return true;
    }

    public void move(int from, int to) {
        if (!validOutOfBounce(from, to)) return;

        // Convert Board indices (a8 = 0) to bit indices (a1 = 0).
        long fromMask = 1L << (from ^ 56);
        long toMask = 1L << (to ^ 56);

        long whitePieces = whitePawns | whiteKnights | whiteBishops | whiteRooks | whiteQueens | whiteKing;
        long blackPieces = blackPawns | blackKnights | blackBishops | blackRooks | blackQueens | blackKing;

        boolean isWhitePiece = (whitePieces & fromMask) != 0;
        boolean isBlackPiece = (blackPieces & fromMask) != 0;

        if (isWhitePiece) {
            if ((whitePieces & toMask) != 0) return;
            if ((blackPieces & toMask) != 0) {
                long keepMask = ~toMask;
                blackPawns &= keepMask;
                blackKnights &= keepMask;
                blackBishops &= keepMask;
                blackRooks &= keepMask;
                blackQueens &= keepMask;
                blackKing &= keepMask;
            }
            // Move white piece
            if ((whitePawns & fromMask) != 0) {
                whitePawns &= ~fromMask;
                whitePawns |= toMask;
            } else if ((whiteKnights & fromMask) != 0) {
                whiteKnights &= ~fromMask;
                whiteKnights |= toMask;
            } else if ((whiteBishops & fromMask) != 0) {
                whiteBishops &= ~fromMask;
                whiteBishops |= toMask;
            } else if ((whiteRooks & fromMask) != 0) {
                whiteRooks &= ~fromMask;
                whiteRooks |= toMask;
            } else if ((whiteQueens & fromMask) != 0) {
                whiteQueens &= ~fromMask;
                whiteQueens |= toMask;
            } else if ((whiteKing & fromMask) != 0) {
                whiteKing &= ~fromMask;
                whiteKing |= toMask;
            }
        } else if (isBlackPiece) {
            if ((blackPieces & toMask) != 0) return;
            if ((whitePieces & toMask) != 0) {
                long keepMask = ~toMask;
                whitePawns &= keepMask;
                whiteKnights &= keepMask;
                whiteBishops &= keepMask;
                whiteRooks &= keepMask;
                whiteQueens &= keepMask;
                whiteKing &= keepMask;
            }
            // Move black piece
            if ((blackPawns & fromMask) != 0) {
                blackPawns &= ~fromMask;
                blackPawns |= toMask;
            } else if ((blackKnights & fromMask) != 0) {
                blackKnights &= ~fromMask;
                blackKnights |= toMask;
            } else if ((blackBishops & fromMask) != 0) {
                blackBishops &= ~fromMask;
                blackBishops |= toMask;
            } else if ((blackRooks & fromMask) != 0) {
                blackRooks &= ~fromMask;
                blackRooks |= toMask;
            } else if ((blackQueens & fromMask) != 0) {
                blackQueens &= ~fromMask;
                blackQueens |= toMask;
            } else if ((blackKing & fromMask) != 0) {
                blackKing &= ~fromMask;
                blackKing |= toMask;
            }
        }
    }

    public void setPiece(int squareIndex, Piece piece) {
        if (!validOutOfBounce(squareIndex)) return;

        long squareMask = 1L << (squareIndex ^ 56);
        long keepMask = ~squareMask;

        blackPawns &= keepMask;
        blackKnights &= keepMask;
        blackBishops &= keepMask;
        blackRooks &= keepMask;
        blackQueens &= keepMask;
        blackKing &= keepMask;

        whitePawns &= keepMask;
        whiteKnights &= keepMask;
        whiteBishops &= keepMask;
        whiteRooks &= keepMask;
        whiteQueens &= keepMask;
        whiteKing &= keepMask;

        if (piece == null) return;

        switch (piece.type()) {
            case PAWN -> {
                switch (piece.color()) {
                    case WHITE -> whitePawns |= squareMask;
                    case BLACK -> blackPawns |= squareMask;
                }
            }

            case KNIGHT -> {
                switch (piece.color()) {
                    case WHITE -> whiteKnights |= squareMask;
                    case BLACK -> blackKnights |= squareMask;
                }
            }

            case BISHOP -> {
                switch (piece.color()) {
                    case WHITE -> whiteBishops |= squareMask;
                    case BLACK -> blackBishops |= squareMask;
                }
            }

            case ROOK -> {
                switch (piece.color()) {
                    case WHITE -> whiteRooks |= squareMask;
                    case BLACK -> blackRooks |= squareMask;
                }
            }

            case QUEEN -> {
                switch (piece.color()) {
                    case WHITE -> whiteQueens |= squareMask;
                    case BLACK -> blackQueens |= squareMask;
                }
            }
            
            case KING -> {
                switch (piece.color()) {
                    case WHITE -> whiteKing |= squareMask;
                    case BLACK -> blackKing |= squareMask;
                }
            }
        }
    }

    public Piece getPiece(int squareIndex) {
        if (!validOutOfBounce(squareIndex)) return null;

        long squareMask = 1L << (squareIndex ^ 56);

        if ((whitePawns & squareMask) != 0) return new Piece(PieceType.PAWN, Color.WHITE);
        if ((whiteKnights & squareMask) != 0) return new Piece(PieceType.KNIGHT, Color.WHITE);
        if ((whiteBishops & squareMask) != 0) return new Piece(PieceType.BISHOP, Color.WHITE);
        if ((whiteRooks & squareMask) != 0) return new Piece(PieceType.ROOK, Color.WHITE);
        if ((whiteQueens & squareMask) != 0) return new Piece(PieceType.QUEEN, Color.WHITE);
        if ((whiteKing & squareMask) != 0) return new Piece(PieceType.KING, Color.WHITE);

        if ((blackPawns & squareMask) != 0) return new Piece(PieceType.PAWN, Color.BLACK);
        if ((blackKnights & squareMask) != 0) return new Piece(PieceType.KNIGHT, Color.BLACK);
        if ((blackBishops & squareMask) != 0) return new Piece(PieceType.BISHOP, Color.BLACK);
        if ((blackRooks & squareMask) != 0) return new Piece(PieceType.ROOK, Color.BLACK);
        if ((blackQueens & squareMask) != 0) return new Piece(PieceType.QUEEN, Color.BLACK);
        if ((blackKing & squareMask) != 0) return new Piece(PieceType.KING, Color.BLACK);

        return null;
    }

    public PieceType getPieceType(int squareIndex) {
        if (!validOutOfBounce(squareIndex)) return null;

        long squareMask = 1L << (squareIndex ^ 56);

        if ((whitePawns & squareMask) != 0 || (blackPawns & squareMask) != 0) return PieceType.PAWN;
        if ((whiteKnights & squareMask) != 0 || (blackKnights & squareMask) != 0) return PieceType.KNIGHT;
        if ((whiteBishops & squareMask) != 0 || (blackBishops & squareMask) != 0) return PieceType.BISHOP;
        if ((whiteRooks & squareMask) != 0 || (blackRooks & squareMask) != 0) return PieceType.ROOK;
        if ((whiteQueens & squareMask) != 0 || (blackQueens & squareMask) != 0) return PieceType.QUEEN;
        if ((whiteKing & squareMask) != 0 || (blackKing & squareMask) != 0) return PieceType.KING;

        return null;
    }

    public int getKingPosition(Color color) {
        long kingMask = (color == Color.WHITE) ? whiteKing : blackKing;
        if (kingMask == 0b0) return -1; // King not found

        int position = Long.numberOfTrailingZeros(kingMask);
        return position ^ 56; // Convert back to Board index
    }

    public long getPawns(Color color) {
        return (color == Color.WHITE) ? whitePawns : blackPawns;
    }

    public int getGamePhase() {
        int phase = 0;

        // Count pieces for both colors
        int knights = Long.bitCount(whiteKnights) + Long.bitCount(blackKnights);
        int bishops = Long.bitCount(whiteBishops) + Long.bitCount(blackBishops);
        int rooks = Long.bitCount(whiteRooks) + Long.bitCount(blackRooks);
        int queens = Long.bitCount(whiteQueens) + Long.bitCount(blackQueens);

        // Calculate phase based on the number of pieces
        phase += knights + bishops + rooks * 2 + queens * 4;

        return phase;
    }

    protected long pieces(Color color, PieceType type) {
        return switch (color) {
            case WHITE -> switch (type) {
                case PAWN -> whitePawns;
                case KNIGHT -> whiteKnights;
                case BISHOP -> whiteBishops;
                case ROOK -> whiteRooks;
                case QUEEN -> whiteQueens;
                case KING -> whiteKing;
            };
            case BLACK -> switch (type) {
                case PAWN -> blackPawns;
                case KNIGHT -> blackKnights;
                case BISHOP -> blackBishops;
                case ROOK -> blackRooks;
                case QUEEN -> blackQueens;
                case KING -> blackKing;
            };
        };
    }

    protected long occupied() {
        return blackPawns | blackKnights | blackBishops | blackRooks | blackQueens | blackKing |
               whitePawns | whiteKnights | whiteBishops | whiteRooks | whiteQueens | whiteKing;
    }

    protected long occupied(Color byColor) {
        return switch (byColor) {
            case WHITE -> whitePawns | whiteKnights | whiteBishops | whiteRooks | whiteQueens | whiteKing;
            case BLACK -> blackPawns | blackKnights | blackBishops | blackRooks | blackQueens | blackKing; 
        };
    }
}
