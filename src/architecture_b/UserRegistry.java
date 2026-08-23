package architecture_b;

import common.Logger;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class UserRegistry {
    // CopyOnWriteArrayList prevents ConcurrentModificationException during broadcast vs disconnect collisions
    private final List<ClientHandler> activeClients = new CopyOnWriteArrayList<>();

    public void registerClient(ClientHandler client) {
        activeClients.add(client);
        Logger.log("REGISTRY", "Registered " + client.getUsername() + ". Active users: " + activeClients.size());
    }

    public void unregisterClient(ClientHandler client) {
        if (activeClients.remove(client)) {
            Logger.log("REGISTRY", "Unregistered " + client.getUsername() + ". Active users: " + activeClients.size());
        }
    }

    /**
     * Broadcasts a message to all active users except the sender.
     */
    public void broadcast(String senderUsername, String message) {
        for (ClientHandler client : activeClients) {
            if (!client.getUsername().equals(senderUsername)) {
                // Simulate micro-delay during iteration to test concurrent modification resistance
                try {
                    Thread.sleep(20);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                client.receiveMessage(senderUsername, message);
            }
        }
    }

    public int getActiveCount() {
        return activeClients.size();
    }
}