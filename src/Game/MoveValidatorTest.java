//package Game;
//
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//import java.util.IllegalFormatWidthException;
//
//import org.junit.jupiter.api.Test;
//
//import Engine.Engine;
//
//public class MoveValidatorTest {
//    @Test
//    void allValidMovesShouldBeValid() {
//        Game game = new Game();
//        assertTrue(game.getAllLegalMoves().size() == 20);
//    }
//
//    @Test
//    void allValidMovesShouldBeValidAfterMove() {
//        Game game = new Game();
//        game.makeMove(52, 36);
//        game.undoLastMove();
//        assertTrue(game.getAllLegalMoves().size() == 20);
//    }
//
//    @Test
//    void queenTakeBestMove() {
//        Game game = new Game();
//        Engine engine = new Engine();
//        Move move = engine.findBestMove(game);
//
//        //throw new RuntimeException(String.valueOf(move.from()) + String.valueOf(move.to()));
//        System.out.println("From: " + move.from());
//        System.out.println("To: " + move.to());
//        assertTrue(move.to() == 44 && move.from() == 52);
//    }
//
//}
//
//
