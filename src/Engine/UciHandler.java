package Engine;

import java.util.Arrays;
import java.util.Scanner;

import Game.Game;
import Game.Move;
import Game.PieceType;

public class UciHandler {
    private static final int DEFAULT_DEPTH = 8;
    private static final int TIMED_DEPTH_LIMIT = 64;
    private Game game = new Game();

    public void run() {
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String command = scanner.nextLine().trim();

            if (command.startsWith("position ")) {
                handlePosition(command);
            } else if (command.equals("go") || command.startsWith("go ")) {
                handleGo(command);
            } else {
                switch (command) {
                    case "uci" -> {
                        System.out.println("id name JCE");
                        System.out.println("id author Andrei Yafremau");
                        System.out.println("uciok");
                    }
                    case "isready" -> System.out.println("readyok");
                    case "ucinewgame" -> game = new Game();
                    case "quit" -> { return; }
                }
            }
            System.out.flush();
        }
    }

    private int squareToIndex(String square) {
        int file = square.charAt(0) - 'a';
        int rank = square.charAt(1) - '1';
    
        if (file < 0 || file > 7 || rank < 0 || rank > 7) {
            throw new IllegalArgumentException("Invalid square: " + square);
        }
    
        return (7 - rank) * 8 + file;
    }

    private String indexToSquare(int index) {
        char file = (char) ('a' + index % 8);
        int rank = 8 - index / 8;
    
        return "" + file + rank;
    }
    
    private String moveToUci(Move move) {
        if (move == null) {
            return "0000";
        }
    
        String result = indexToSquare(move.from())
                      + indexToSquare(move.to());
    
        if (move.promotion() != null) {
            char promotion = switch (move.promotion()) {
                case QUEEN -> 'q';
                case ROOK -> 'r';
                case BISHOP -> 'b';
                case KNIGHT -> 'n';
                default -> throw new IllegalArgumentException("Invalid promotion");
            };
    
            result += promotion;
        }
    
        return result;
    }

    private void handlePosition(String command) {
        String[] parts = command.split("\\s+");
        int index = 1; // Start after "position"

        if (parts[index].equals("startpos")) {
            game = new Game();
            index++;
        } else if (parts[index].equals("fen")) {
            int fenEnd = index + 7;
            if (parts.length < fenEnd || (parts.length > fenEnd && !parts[fenEnd].equals("moves"))) {
                System.err.println("Expected six FEN fields followed by optional moves");
                return;
            }
            String fen = String.join(" ", Arrays.copyOfRange(parts, index + 1, fenEnd));
            try {
                game.fenPosition(fen);
            } catch (IllegalArgumentException error) {
                System.err.println(error.getMessage());
                return;
            }
            index = fenEnd;
        }

        if (index < parts.length && parts[index].equals("moves")) {
            index++;
            while (index < parts.length) {
                String moveStr = parts[index++];
                int fromMove = squareToIndex(moveStr.substring(0, 2));
                int toMove = squareToIndex(moveStr.substring(2, 4));
                if (moveStr.length() == 5) { // Promotion
                    char promotionChar = moveStr.charAt(4);
                    PieceType promotionType;
                    switch (promotionChar) {
                        case 'q' -> promotionType = PieceType.QUEEN;
                        case 'r' -> promotionType = PieceType.ROOK;
                        case 'b' -> promotionType = PieceType.BISHOP;
                        case 'n' -> promotionType = PieceType.KNIGHT;
                        default -> throw new IllegalArgumentException("Invalid promotion piece: " + promotionChar);
                    }
                    game.makeMove(fromMove, toMove, promotionType);
                } else {
                    game.makeMove(fromMove, toMove);
                }
            }
        }
    }

    private void handleGo(String command) {
        String[] parts = command.split("\\s+");
        Integer requestedDepth = null;
        long moveTimeMs = 0;
        for (int i = 1; i + 1 < parts.length; i++) {
            switch (parts[i]) {
                case "depth" -> requestedDepth = Integer.parseInt(parts[++i]);
                case "movetime" -> moveTimeMs = Long.parseLong(parts[++i]);
            }
        }

        int searchDepth = moveTimeMs > 0 ? TIMED_DEPTH_LIMIT : DEFAULT_DEPTH;
        if (requestedDepth != null) {
            searchDepth = requestedDepth;
        }

        Engine engine = new Engine();
        long start = System.nanoTime();

        long searchBudgetMs = moveTimeMs > 0 ? Math.max(1L, moveTimeMs - Math.min(50L, moveTimeMs / 10)) : 0L;

        Move bestMove = engine.findBestMove(game, searchDepth, searchBudgetMs, this::reportSearchProgress);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("info string Search time: " + elapsedMs + " ms");

        System.out.println("bestmove " + moveToUci(bestMove));
    }

    private void reportSearchProgress(Search.IterationInfo info) {
        long elapsedMs = info.elapsedNanos() / 1_000_000;
        long nps = (long) (info.nodes() * 1_000_000_000.0 / Math.max(1L, info.elapsedNanos()));
        String score = "cp " + info.score();
        int magnitude = Math.abs(info.score());
        if (magnitude >= Search.MATE_THRESHOLD) {
            // Main search adds remaining depth to mate scores, while quiescence subtracts extra plies.
            int matePlies = info.depth() + Search.MATE_SCORE - magnitude;
            int mateMoves = (matePlies + 1) / 2;
            score = "mate " + (info.score() > 0 ? mateMoves : -mateMoves);
        }
        System.out.println("info depth " + info.depth() + " score " + score
            + " nodes " + info.nodes() + " time " + elapsedMs + " nps " + nps);
        System.out.flush();
    }
}
