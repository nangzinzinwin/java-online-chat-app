import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Multi-threaded TCP chat server that accepts multiple client connections
 * and broadcasts incoming messages to all connected clients.
 */
public class ChatServer {

    private static final int PORT = 12345;
    private static final Set<PrintWriter> clientWriters = ConcurrentHashMap.newKeySet();
    private static final AtomicInteger clientIdCounter = new AtomicInteger(0);

    public static void main(String[] args) {
        System.out.println("Chat Server is running on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                int userId = clientIdCounter.incrementAndGet();
                new Thread(new ClientHandler(clientSocket, userId)).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all currently connected clients.
     */
    private static void broadcastMessage(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
    }

    /**
     * Handles communication for a single connected client on its own thread.
     */
    private static class ClientHandler implements Runnable {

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

                System.out.println("User " + userId + " connected.");
                out.println("Welcome! You are User " + userId);

                String message;
                while ((message = in.readLine()) != null) {
                    String formattedMessage = "User " + userId + ": " + message;
                    System.out.println(formattedMessage);
                    broadcastMessage(formattedMessage);
                }
            } catch (IOException e) {
                System.out.println("Connection lost with User " + userId + ".");
            } finally {
                if (out != null) {
                    clientWriters.remove(out);
                }
                closeSocket();
                System.out.println("User " + userId + " disconnected.");
            }
        }

        private void closeSocket() {
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                System.err.println("Error closing socket for User " + userId + ": " + e.getMessage());
            }
        }
    }
}
