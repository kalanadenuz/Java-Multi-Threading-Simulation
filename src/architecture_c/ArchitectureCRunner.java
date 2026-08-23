package architecture_c;

import common.Logger;
import java.util.Arrays;
import java.util.List;

public class ArchitectureCRunner {

    public static void runDemo() {
        System.out.println("==========================================================================");
        System.out.println("   ARCHITECTURE (C): THREAD-PER-OBJECT (TIC-TAC-TOE GAME SIMULATION)      ");
        System.out.println("==========================================================================\n");

        GameBoard board = new GameBoard();

        // Moves sequence designed to demonstrate turns, win check, and deadlock prevention
        // Board outcome: Player X wins top row (0,0), (0,1), (0,2)
        List<int[]> movesX = Arrays.asList(
                new int[]{0, 0}, // Turn 1 (X)
                new int[]{0, 1}, // Turn 3 (X)
                new int[]{0, 2} // Turn 5 (X Wins!)
        );

        List<int[]> movesO = Arrays.asList(
                new int[]{1, 0}, // Turn 2 (O)
                new int[]{1, 1}, // Turn 4 (O)
                new int[]{2, 2} // Turn 6 (Unreached due to game end)
        );

        Thread threadX = new Thread(new PlayerThread('X', board, movesX), "Thread-PlayerX");
        Thread threadO = new Thread(new PlayerThread('O', board, movesO), "Thread-PlayerO");

        Logger.log("GAME", "Starting Tic-Tac-Toe match between Thread-PlayerX and Thread-PlayerO...");

        // Start both threads simultaneously
        threadX.start();
        threadO.start();

        try {
            threadX.join();
            threadO.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Logger.log("GAME", "Simulation Finished. Final Result: " + board.getWinner() + "\n");
    }
}
