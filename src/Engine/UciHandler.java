package Engine;

import java.util.Scanner;

import Game.Game;
import Game.Move;
import Game.PieceType;

public class UciHandler {
    private Game game = new Game();
    private int depth = 5;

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
        String[] parts = command.split(" ");
        int index = 1; // Start after "position"

        if (parts[index].equals("startpos")) {
            game = new Game();
            index++;
        } else if (parts[index].equals("fen")) {
            // TODO
            System.err.println("FEN parsing not implemented yet.");
            return;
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
        String[] parts = command.split(" ");
        int depth = this.depth; // Default depth
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].equals("depth") && i + 1 < parts.length) {
                depth = Integer.parseInt(parts[i + 1]);
                break;
            }
        }

        //System.err.println("info string Searching for best move..." + " Current depth: " + this.depth);
        Engine engine = new Engine();
        depth = 5;
        long start = System.nanoTime();
        Move bestMove = engine.findBestMove(game, depth);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("info string Search time: " + elapsedMs + " ms");

        System.out.println("bestmove " + moveToUci(bestMove));
    }
}
