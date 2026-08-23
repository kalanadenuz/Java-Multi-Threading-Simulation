package architecture_c;

import common.Logger;

public class GameBoard {
    private final char[][] board = new char[3][3];
    private char currentTurn = 'X'; // Player X always starts
    private boolean gameOver = false;
    private String winner = null;
    private int moveCount = 0;

    public GameBoard() {
        // Initialize empty board
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = ' ';
            }
        }
    }

    /**
     * Synchronized method providing mutual exclusion and wait/notify coordination.
     */
    public synchronized boolean makeMove(char playerSymbol, int row, int col) throws InterruptedException {
        // 1. Guard Condition: Wait until it is this player's turn or game is over
        while (currentTurn != playerSymbol && !gameOver) {
            Logger.log("GAME", "Player " + playerSymbol + " is waiting for their turn...");
            wait(); // Releases the monitor lock and suspends thread
        }

        // If game ended while waiting, exit
        if (gameOver) {
            return false;
        }

        // 2. Validate cell availability
        if (board[row][col] != ' ') {
            Logger.log("GAME-WARN", "Cell (" + row + "," + col + ") is already occupied! Retrying...");
            return false;
        }

        // 3. Make Move (Mutual Exclusion guaranteed by synchronized)
        board[row][col] = playerSymbol;
        moveCount++;
        Logger.log("GAME-MOVE", "Player " + playerSymbol + " placed mark at (" + row + ", " + col + ")");
        printBoard();

        // 4. Check Arbiter Win/Draw Conditions
        if (checkWin(playerSymbol)) {
            gameOver = true;
            winner = "Player " + playerSymbol;
            Logger.log("GAME-OVER", "Winner declared: " + winner + "!");
            notifyAll(); // Wake up any waiting player to prevent deadlock
            return true;
        } else if (moveCount == 9) {
            gameOver = true;
            winner = "DRAW";
            Logger.log("GAME-OVER", "Game ended in a DRAW!");
            notifyAll();
            return true;
        }

        // 5. Switch Turn and Notify other player
        currentTurn = (currentTurn == 'X') ? 'O' : 'X';
        Logger.log("GAME-TURN", "Turn switched to Player " + currentTurn);
        notifyAll(); // Wake up the other player thread
        return true;
    }

    private boolean checkWin(char s) {
        // Check rows and columns
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == s && board[i][1] == s && board[i][2] == s) return true;
            if (board[0][i] == s && board[1][i] == s && board[2][i] == s) return true;
        }
        // Check diagonals
        if (board[0][0] == s && board[1][1] == s && board[2][2] == s) return true;
        return board[0][2] == s && board[1][1] == s && board[2][0] == s;
    }

    public synchronized boolean isGameOver() {
        return gameOver;
    }

    public synchronized String getWinner() {
        return winner;
    }

    private void printBoard() {
        System.out.println("\n-------------");
        for (int i = 0; i < 3; i++) {
            System.out.print("| ");
            for (int j = 0; j < 3; j++) {
                System.out.print(board[i][j] + " | ");
            }
            System.out.println("\n-------------");
        }
        System.out.println();
    }
}