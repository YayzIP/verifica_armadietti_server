package ahnx.scuola;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    private final ServerSocket serverSocket;
    private final ExecutorService threadPool;
    private volatile boolean running = true;

    private volatile Map<String, Integer> free;
    private final ArrayList<String> users;

    public Server(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        threadPool = Executors.newCachedThreadPool();

        free = new HashMap<>();
        free.put("A", 40);
        free.put("B", 35);
        free.put("C", 25);

        users = new ArrayList<>();
    }

    public void start() {
        System.out.println("Server started. Waiting for clients...");

        while (running) {
            try {
                // Wait for client
                Socket socket = serverSocket.accept();
                System.out.println("Client connected from " + socket.getRemoteSocketAddress());
                ClientHandler client = new ClientHandler(socket);

                // Create a thread
                Session session = new Session(client, free, users);
                threadPool.execute(session);

            } catch (IOException e) {
                if (running) {
                    System.err.println("Error accepting connection: " + e.getMessage());
                }
            }
        }
    }

    public void stop() {
        running = false;
        threadPool.shutdown();
        try {
            serverSocket.close();
        } catch (IOException e) {
            System.err.println("Error closing server: " + e.getMessage());
        }
    }
}