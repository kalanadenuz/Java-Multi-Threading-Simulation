package architecture_a;

import common.Logger;

public class MockPaymentService {

public static boolean processPayment(String customerId, long delayMs) {
Logger.log("PAYMENT", "Initiating payment for " + customerId + " (Simulating " + delayMs + "ms blocking I/O)...");
try {
Thread.sleep(delayMs);
} catch (InterruptedException e) {
Logger.log("PAYMENT", "Payment interrupted for " + customerId);
Thread.currentThread().interrupt();
return false;
}
Logger.log("PAYMENT", "Payment APPROVED for " + customerId);
return true;
}
}