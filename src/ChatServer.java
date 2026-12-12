import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatServer {

    private static final int DEFAULT_PORT = 12345;

    private final int port;
    private final Set<PrintWriter> clientWriters = ConcurrentHashMap.newKeySet();
    private final AtomicInteger clientIdCounter = new AtomicInteger(0);
    private ServerSocket serverSocket;
    private volatile boolean running = false;

    public ChatServer(int port) {
        this.port = port;
    }

    public static void main(String[] args) {
        new ChatServer(DEFAULT_PORT).start();
    }

    public void start() {
        running = true;
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Chat Server is running on port " + port + "...");

            while (running) {
                Socket clientSocket = serverSocket.accept();
                int userId = clientIdCounter.incrementAndGet();
                new Thread(new ClientHandler(clientSocket, userId)).start();
            }
        } catch (IOException e) {
            if (running) {
                System.err.println("Server error: " + e.getMessage());
            }
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }

    private void broadcastMessage(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
    }

    private class ClientHandler implements Runnable {

        private final Socket socket;
        private final int userId;

        public ClientHandler(Socket socket, int userId) {
            this.socket = socket;
            this.userId = userId;
        }

        @Override
        public void run() {
            PrintWriter out = null;

            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
            ) {
                out = writer;
                clientWriters.add(out);

                out.println("Welcome! You are User " + userId);

                String message;
                while ((message = in.readLine()) != null) {
                    broadcastMessage("User " + userId + ": " + message);
                }
            } catch (IOException e) {
                // Client disconnected
            } finally {
                if (out != null) {
                    clientWriters.remove(out);
                }
                closeSocket();
            }
        }

        private void closeSocket() {
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException ignored) {
            }
        }
    }
}
