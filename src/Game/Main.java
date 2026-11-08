package Game;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Game game = new Game();
        while (true) {
            System.out.print("Move: ");
            String move = scanner.nextLine();
            if (move.equals("q")) break;
            else if (move.equals("p")) {
                boolean prev = game.undoLastMove();
                if (prev) System.out.println("Previous move undone");
                else System.out.println("No previous move to undo");
            }
            else if (move.equals("s")) {
                System.out.println(game.getGameStatus());
            }

            else if (move.length() == 4) {
                int fromMove = Square.valueOf(move.substring(0, 2).toUpperCase()).index();
                int toMove = Square.valueOf(move.substring(2).toUpperCase()).index();
                System.out.println(game.makeMove(fromMove, toMove));
            }

            else if (move.length() == 5) { // move with promotion like e7e8q
                int fromMove = Square.valueOf(move.substring(0, 2).toUpperCase()).index();
                int toMove = Square.valueOf(move.substring(2, 4).toUpperCase()).index();
                char promotionChar = move.charAt(4);
                PieceType promotionType;
                switch (promotionChar) {
                    case 'q' -> promotionType = PieceType.QUEEN;
                    case 'r' -> promotionType = PieceType.ROOK;
                    case 'b' -> promotionType = PieceType.BISHOP;
                    case 'n' -> promotionType = PieceType.KNIGHT;
                    default -> {
                        System.out.println("Invalid promotion piece");
                        continue;
                    }
                }
                System.out.println(game.makeMove(fromMove, toMove, promotionType));
            }
            
            else System.out.println("Unresolved input"); 
        }
        scanner.close();
    }
}
