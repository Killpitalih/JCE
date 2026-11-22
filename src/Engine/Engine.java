package Engine;

import java.util.function.Consumer;

import Game.Game;
import Game.Move;

public class Engine {
    final private Search search = new Search();

    public Move findBestMove(Game game, int depth) {
        return search.findBestMove(game, depth);
    }

    public Move findBestMove(Game game, int depth, long moveTimeMs) {
        return search.findBestMove(game, depth, moveTimeMs);
    }

    Move findBestMove(Game game, int depth, long moveTimeMs, Consumer<Search.IterationInfo> reportProgress) {
        return search.findBestMove(game, depth, moveTimeMs, reportProgress);
    }
}
