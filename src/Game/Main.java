package Game;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Move: ");
            String move = scanner.nextLine();
            if (move.equals("q")) break;

            else if (move.length() == 4) {
                int fromMove = Square.valueOf(move.substring(0, 2).toUpperCase()).index();
                int toMove = Square.valueOf(move.substring(2).toUpperCase()).index();
            }
            
            else System.out.println("Unresolved input"); 
        }
        scanner.close();
    }
}
