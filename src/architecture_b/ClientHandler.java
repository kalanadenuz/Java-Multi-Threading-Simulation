package architecture_b;

import common.Logger;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClientHandler implements Runnable {
    private final String username;
    private final UserRegistry registry;
    private final BlockingQueue<String> incomingMessages = new LinkedBlockingQueue<>();
    private volatile boolean running = true;
    private Thread threadRef;

    public ClientHandler(String username, UserRegistry registry) {
        this.username = username;
        this.registry = registry;
    }

    public String getUsername() {
        return username;
    }

    /**
     * Receives a message routed from another client and queues it for processing.
     */
    public void receiveMessage(String fromUser, String message) {
        if (running) {
            incomingMessages.offer("[" + fromUser + "]: " + message);
        }
    }

    /**
     * Sends a message to all other active users via the shared registry.
     */
    public void sendMessage(String message) {
        Logger.log("CHAT-SEND", username + " broadcasting: \"" + message + "\"");
        registry.broadcast(this.username, message);
    }

    /**
     * Disconnects the user and removes them gracefully from the registry.
     */
    public void disconnect() {
        if (!running) return;
        running = false;
        Logger.log("SESSION", username + " requested logout.");
        registry.unregisterClient(this);
        if (threadRef != null) {
            threadRef.interrupt(); // Interrupt any waiting state
        }
    }

    @Override
    public void run() {
        this.threadRef = Thread.currentThread();
        Logger.log("SESSION", "Connection established for " + username);
        
        try {
            while (running) {
                // Poll for incoming broadcast messages to print
                String msg = incomingMessages.poll();
                if (msg != null) {
                    Logger.log("CHAT-RECV", username + " received: " + msg);
                }
                Thread.sleep(50); // Prevent tight busy-wait loop
            }
        } catch (InterruptedException e) {
            // Normal exit pathway on thread interruption
        } catch (Exception e) {
            // Requirement 5: Fault Tolerance
            Logger.log("ERROR", "Exception in session for " + username + ": " + e.getMessage());
        } finally {
            Logger.log("SESSION", "Thread terminated cleanly for " + username);
        }
    }
}