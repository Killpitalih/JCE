package Game;

public class GameState {
    private Color nextMovingColor;

    private boolean whiteCanCastleKingside;
    private boolean whiteCanCastleQueenside;

    private boolean blackCanCastleKingside;
    private boolean blackCanCastleQueenside;

    private int enPassantTarget;

    public GameState() {
        nextMovingColor = Color.WHITE;
        whiteCanCastleQueenside = true;
        whiteCanCastleKingside = true;
        blackCanCastleQueenside = true;
        blackCanCastleKingside = true;
        enPassantTarget = -1;
    }

    public GameState(GameState previous) {
        this.nextMovingColor = previous.nextMovingColor;
        this.whiteCanCastleQueenside = previous.whiteCanCastleQueenside;
        this.whiteCanCastleKingside = previous.whiteCanCastleKingside;
        this.blackCanCastleQueenside = previous.blackCanCastleQueenside;
        this.blackCanCastleKingside = previous.blackCanCastleKingside;
        this.enPassantTarget = previous.enPassantTarget;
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

    public void setEnPassantTarget(int squareIndex) {
        enPassantTarget = squareIndex;
    }

    public void clearEnPassantTarget() {
        enPassantTarget = -1;
    }

    public int getEnPassantTarget() {
        return enPassantTarget;
    }

    public Color nextColorMove() {
        return nextMovingColor;
    }
}
