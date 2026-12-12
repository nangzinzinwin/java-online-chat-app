import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatServerTest {

    private static final int TEST_PORT = 12346;
    private ChatServer server;

    @BeforeEach
    void setUp() throws InterruptedException {
        server = new ChatServer(TEST_PORT);
        Thread serverThread = new Thread(server::start);
        serverThread.setDaemon(true);
        serverThread.start();
        Thread.sleep(200); // Wait for server socket to bind
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void testClientReceivesUniqueWelcomeMessage() throws IOException {
        try (
            Socket client1 = new Socket("localhost", TEST_PORT);
            BufferedReader in1 = new BufferedReader(new InputStreamReader(client1.getInputStream()));
            Socket client2 = new Socket("localhost", TEST_PORT);
            BufferedReader in2 = new BufferedReader(new InputStreamReader(client2.getInputStream()))
        ) {
            assertEquals("Welcome! You are User 1", in1.readLine());
            assertEquals("Welcome! You are User 2", in2.readLine());
        }
    }

    @Test
    void testMessageBroadcastBetweenClients() throws IOException {
        try (
            Socket client1 = new Socket("localhost", TEST_PORT);
            BufferedReader in1 = new BufferedReader(new InputStreamReader(client1.getInputStream()));
            PrintWriter out1 = new PrintWriter(client1.getOutputStream(), true);

            Socket client2 = new Socket("localhost", TEST_PORT);
            BufferedReader in2 = new BufferedReader(new InputStreamReader(client2.getInputStream()))
        ) {
            // Consume welcome messages
            in1.readLine();
            in2.readLine();

            // Client 1 sends a message
            out1.println("Hello everyone!");

            // Both clients should receive the broadcast
            assertEquals("User 1: Hello everyone!", in1.readLine());
            assertEquals("User 1: Hello everyone!", in2.readLine());
        }
    }
}
