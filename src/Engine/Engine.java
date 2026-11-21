package Engine;

import Game.Game;
import Game.Move;

public class Engine {
    final private Search search = new Search();

    public Move findBestMove(Game game, int depth) {
        return search.findBestMove(game, depth);
    }
}
