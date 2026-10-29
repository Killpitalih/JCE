package Game;

public class Game {
    private Board board;
    private Color nextMovingColor;

    private boolean whiteCanCastleKingside;
    private boolean whiteCanCastleQueenside;

    private boolean blackCanCastleKingside;
    private boolean blackCanCastleQueenside;

    public boolean undoLastMove() {
        return false;
    }


}
