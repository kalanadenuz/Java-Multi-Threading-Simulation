package architecture_b;

import common.Logger;
import java.util.ArrayList;
import java.util.List;

public class ArchitectureBRunner {

    public static void runDemo() {
        System.out.println("==========================================================================");
        System.out.println("   ARCHITECTURE (B): THREAD-PER-CONNECTION (CHAT SERVER SIMULATION)      ");
        System.out.println("==========================================================================\n");

        UserRegistry registry = new UserRegistry();
        List<ClientHandler> clients = new ArrayList<>();
        List<Thread> clientThreads = new ArrayList<>();

        // 1. Initialize 4 connected user sessions (Dedicated Thread per User)
        String[] usernames = {"Alice", "Bob", "Charlie", "Diana"};
        for (String name : usernames) {
            ClientHandler handler = new ClientHandler(name, registry);
            clients.add(handler);
            registry.registerClient(handler);
            Thread t = new Thread(handler, "ConnThread-" + name);
            clientThreads.add(t);
            t.start();
        }

        sleep(300);

        // 2. Demonstration: Broadcasting messages
        System.out.println("\n--- DEMO 1: Message Broadcasting ---");
        clients.get(0).sendMessage("Hello everyone! Glad to be here."); // Alice sends
        sleep(500);

        clients.get(1).sendMessage("Hey Alice! Welcome to the chat.");  // Bob sends
        sleep(500);

        // 3. Demonstration: Concurrent Broadcast vs. Disconnect (Race Condition Edge Case)
        System.out.println("\n--- DEMO 2: Broadcast during Concurrent Disconnect (No CME) ---");
        Thread broadcastThread = new Thread(() -> {
            clients.get(2).sendMessage("I am sending an important broadcast to all active members!"); // Charlie sends
        }, "Broadcaster-Charlie");

        Thread disconnectThread = new Thread(() -> {
            clients.get(1).disconnect(); // Bob disconnects at the exact same moment
        }, "Disconnector-Bob");

        broadcastThread.start();
        disconnectThread.start();

        try {
            broadcastThread.join();
            disconnectThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        sleep(600);

        // 4. Demonstration: Graceful shutdown of remaining sessions
        System.out.println("\n--- DEMO 3: Graceful Teardown of All Remaining Sessions ---");
        for (ClientHandler client : clients) {
            client.disconnect();
        }

        for (Thread t : clientThreads) {
            try {
                t.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        Logger.log("SERVER", "Chat Server Simulation ended. Active remaining: " + registry.getActiveCount() + "\n");
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
