package architecture_a;

import common.Logger;
import java.util.concurrent.locks.ReentrantLock;

public class InventoryStore {
    private int stock;
    private final boolean synchronizedMode;
    private final ReentrantLock lock = new ReentrantLock();

    public InventoryStore(int initialStock, boolean synchronizedMode) {
        this.stock = initialStock;
        this.synchronizedMode = synchronizedMode;
    }

    public boolean purchase(String customerId, int quantity) {
        if (!synchronizedMode) {
            // Unsynchronized path: Deliberate race condition demonstration
            if (stock >= quantity) {
                try {
                    Thread.sleep(10); // Context switch amplifier
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                stock -= quantity;
                Logger.log("INVENTORY", customerId + " bought " + quantity + " item(s). Remaining stock: " + stock);
                return true;
            } else {
                Logger.log("INVENTORY", "FAILED: Insufficient stock for " + customerId + ". Current: " + stock);
                return false;
            }
        } else {
            // Synchronized path: Thread-safe using ReentrantLock
            lock.lock();
            try {
                if (stock >= quantity) {
                    stock -= quantity;
                    Logger.log("INVENTORY", customerId + " bought " + quantity + " item(s). Remaining stock: " + stock);
                    return true;
                } else {
                    Logger.log("INVENTORY", "FAILED: Insufficient stock for " + customerId + ". Current: " + stock);
                    return false;
                }
            } finally {
                lock.unlock();
            }
        }
    }

    public int getStock() {
        return stock;
    }
}
