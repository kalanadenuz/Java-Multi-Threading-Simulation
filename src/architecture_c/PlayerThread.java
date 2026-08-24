package architecture_c;

import common.Logger;
import java.util.List;

public class PlayerThread implements Runnable {

    private final char symbol;
    private final GameBoard board;
    private final List<int[]> plannedMoves; 

    public PlayerThread(char symbol, GameBoard board, List<int[]> plannedMoves) {
        this.symbol = symbol;
        this.board = board;
        this.plannedMoves = plannedMoves;
    }

    @Override
    public void run() {
        Logger.log("PLAYER", "Player " + symbol + " thread initialized.");
        int moveIndex = 0;

        try {
            while (!board.isGameOver() && moveIndex < plannedMoves.size()) {
                int[] move = plannedMoves.get(moveIndex);

                
                boolean success = board.makeMove(symbol, move[0], move[1]);
                if (success) {
                    moveIndex++;
                }

                
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            Logger.log("PLAYER", "Player " + symbol + " interrupted.");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            
            Logger.log("ERROR", "Exception in Player " + symbol + ": " + e.getMessage());
        } finally {
            Logger.log("PLAYER", "Player " + symbol + " session concluded.");
        }
    }
}
