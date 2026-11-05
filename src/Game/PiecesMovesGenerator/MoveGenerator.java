package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.GameState;

public interface MoveGenerator {
    List<Integer> generateMoves(int squareIndex, Board board, GameState state);
}
