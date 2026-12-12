import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Console-based chat client that connects to the ChatServer,
 * listens for incoming messages on a background thread, and sends user input.
 */
public class ChatClient {

    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;
    private static final String EXIT_COMMAND = "exit";

    public static void main(String[] args) {
        try (
            Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in)
        ) {
            System.out.println("Connected to chat server.");

            // Start a background thread to receive messages from the server
            Thread listenerThread = new Thread(() -> listenForMessages(in));
            listenerThread.setDaemon(true);
            listenerThread.start();

            // Read user input from the console and send it to the server
            sendMessages(scanner, out);

        } catch (IOException e) {
            System.err.println("Connection error: " + e.getMessage());
        }
    }

    private static void listenForMessages(BufferedReader in) {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                System.out.println(message);
            }
        } catch (IOException e) {
            System.out.println("Disconnected from server.");
        }
    }

    private static void sendMessages(Scanner scanner, PrintWriter out) {
        while (scanner.hasNextLine()) {
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase(EXIT_COMMAND)) {
                System.out.println("Disconnecting from chat...");
                break;
            }
            out.println(message);
        }
    }
}
