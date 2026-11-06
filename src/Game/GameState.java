package Game;

public class GameState {
    private Color nextMovingColor;

    private boolean whiteCanCastleKingside;
    private boolean whiteCanCastleQueenside;

    private boolean blackCanCastleKingside;
    private boolean blackCanCastleQueenside;

    private int enPassantPawnSquare;

    public GameState() {
        nextMovingColor = Color.WHITE;
        whiteCanCastleQueenside = true;
        whiteCanCastleKingside = true;
        blackCanCastleQueenside = true;
        blackCanCastleKingside = true;
        enPassantPawnSquare = -1;
    }

    public GameState(GameState previous) {
        this.nextMovingColor = previous.nextMovingColor;
        this.whiteCanCastleQueenside = previous.whiteCanCastleQueenside;
        this.whiteCanCastleKingside = previous.whiteCanCastleKingside;
        this.blackCanCastleQueenside = previous.blackCanCastleQueenside;
        this.blackCanCastleKingside = previous.blackCanCastleKingside;
        this.enPassantPawnSquare = previous.enPassantPawnSquare;
    }

    public void switchTurn() {
        nextMovingColor = nextMovingColor.opposite();
    }

    public void removeWhiteKingCastleRight() {
        whiteCanCastleKingside = false;
    }

    public void removeWhiteQueenCastleRight() {
        whiteCanCastleQueenside = false;
    }

    public void removeBlackKingCastleRight() {
        blackCanCastleKingside = false;
    }

    public void removeBlackQueenCastleRight() {
        blackCanCastleQueenside = false;
    }

    public boolean canWhiteCastleKingside() {
        return whiteCanCastleKingside;
    }

    public boolean canWhiteCastleQueenside() {
        return whiteCanCastleQueenside;
    }

    public boolean canBlackCastleKingside() {
        return blackCanCastleKingside;
    }

    public boolean canBlackCastleQueenside() {
        return blackCanCastleQueenside;
    }

    public void setEnPassantPawnSquare(int squareIndex) {
        enPassantPawnSquare = squareIndex;
    }

    public void clearEnPassantPawnSquare() {
        enPassantPawnSquare = -1;
    }

    public int getEnPassantPawnSquare() {
        return enPassantPawnSquare;
    }

    public Color getNextColorMove() {
        return nextMovingColor;
    }
}
