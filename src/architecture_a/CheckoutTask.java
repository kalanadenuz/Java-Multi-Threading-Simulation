package architecture_a;

import common.Logger;

public class CheckoutTask implements Runnable {
private final String customerId;
private final int quantity;
private final InventoryStore inventoryStore;
private final long paymentDelayMs;

public CheckoutTask(String customerId, int quantity, InventoryStore inventoryStore, long paymentDelayMs) {
this.customerId = customerId;
this.quantity = quantity;
this.inventoryStore = inventoryStore;
this.paymentDelayMs = paymentDelayMs;
}
@Override
public void run() {
try {
Logger.log("CHECKOUT", "Picked up request for " + customerId);

// 1. Process payment (simulates blocking I/O)
boolean paymentSuccess = MockPaymentService.processPayment(customerId, paymentDelayMs);

// 2. Decrement inventory upon successful payment
if (paymentSuccess) {
boolean purchaseSuccess = inventoryStore.purchase(customerId, quantity);
if (purchaseSuccess) {
Logger.log("CHECKOUT", "SUCCESS: Order finalized for " + customerId);
} else {
Logger.log("CHECKOUT", "REJECTED: Insufficient inventory for " + customerId);
}
}
} catch (Exception e) {
// Requirement 5: Fault Tolerance - single thread failure must not kill JVM
Logger.log("ERROR", "Unhandled task exception for " + customerId + ": " + e.getMessage());
}
}
}