import Engine.Engine;
import Game.Game;

public class Main {
     public static void main(String[] args) {
         Game game = new Game();
         Engine engine = new Engine();

         game.makeMove(53, 45); // f2f3
         game.makeMove(12, 28); // e7e5
         game.makeMove(54, 38); // g2g4

         System.out.println(engine.findBestMove(game));
    }
}
