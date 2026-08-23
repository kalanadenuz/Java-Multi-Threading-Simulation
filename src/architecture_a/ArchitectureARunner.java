package architecture_a;

import common.Logger;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ArchitectureARunner {

    public static void runDemo() {
        System.out.println("==========================================================================");
        System.out.println("   ARCHITECTURE (A): THREAD-PER-REQUEST (E-COMMERCE CHECKOUT SIMULATION)  ");
        System.out.println("==========================================================================\n");

        System.out.println(">>> DEMO 1: Exposing Race Condition (Unsynchronized, Initial Stock = 5, 10 Concurrent Requests)");
        runSimulation(false, 5, 10, 10, 50);

        System.out.println("\n>>> DEMO 2: Thread-Safe Inventory & Thread Exhaustion (Pool Size = 3, Initial Stock = 5, 12 Requests)");
        runSimulation(true, 5, 12, 3, 800);
    }

    private static void runSimulation(boolean synchronizedMode, int initialStock, int totalRequests, int poolSize, long paymentDelayMs) {
        InventoryStore store = new InventoryStore(initialStock, synchronizedMode);
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);

        Logger.log("SERVER", "ThreadPool initialized with " + poolSize + " worker threads. Initial Stock: " + initialStock);

        for (int i = 1; i <= totalRequests; i++) {
            String customerId = "Customer-" + String.format("%02d", i);
            executor.submit(new CheckoutTask(customerId, 1, store, paymentDelayMs));
        }

        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        Logger.log("SERVER", "Simulation Complete. Final Remaining Stock: " + store.getStock() + "\n");
    }
}
