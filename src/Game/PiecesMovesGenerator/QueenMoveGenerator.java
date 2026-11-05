package Game.PiecesMovesGenerator;

import java.util.List;

import Game.Board;
import Game.GameState;

public class QueenMoveGenerator implements MoveGenerator {
    @Override
    public List<Integer> generateMoves(int squareIndex, Board board, GameState state) {
        List<Integer> moves = new java.util.ArrayList<>();
        RookMoveGenerator rookMoveGenerator = new RookMoveGenerator();
        BishopMoveGenerator bishopMoveGenerator = new BishopMoveGenerator();

        moves.addAll(rookMoveGenerator.generateMoves(squareIndex, board, state));
        moves.addAll(bishopMoveGenerator.generateMoves(squareIndex, board, state));

        return moves;
    }
}
