package Engine;

import Game.Move;

public class ScoredMove {
    private Move move;
    private int score;
    private final boolean quiet;

    public ScoredMove(Move move, int score) {
        this(move, score, false);
    }

    public ScoredMove(Move move, int score, boolean quiet) {
        this.move = move;
        this.score = score;
        this.quiet = quiet;
    }

    public boolean isQuiet() {
        return quiet;
    }

    public Move getMove() {
        return move;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setMove(Move move) {
        this.move = move;
    }
}
