package Engine;

import Game.Move;

public class ScoredMove {
    private Move move;
    private int score;

    public ScoredMove(Move move, int score) {
        this.move = move;
        this.score = score;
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
