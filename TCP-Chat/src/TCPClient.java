
import java.io.*;
import java.net.*;

public class TCPClient {

    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {

        try {

            // Connect to the server
            Socket socket = new Socket(SERVER_IP, SERVER_PORT);

            System.out.println("Connected to TCP Server!");

            // Create input and output streams
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter output = new PrintWriter(
                    socket.getOutputStream(), true);

            // Send username
            BufferedReader keyboard = new BufferedReader(
                    new InputStreamReader(System.in));

            System.out.print("Enter your username: ");
            String username = keyboard.readLine();

            output.println(username);

            // Thread for receiving messages
            Thread receiver = new Thread(() -> {

                try {

                    String message;

                    while ((message = input.readLine()) != null) {
                        System.out.println(message);
                    }

                } catch (IOException e) {
                    System.out.println("Disconnected from server.");
                }

            });

            receiver.start();

            // Send messages
            String message;

            System.out.println("You can now send messages.");
            System.out.println("Type /exit to disconnect.");

            while ((message = keyboard.readLine()) != null) {

                if (message.equalsIgnoreCase("/exit")) {
                    break;
                }

                output.println(message);
            }

            // Close connection
            socket.close();

            System.out.println("Disconnected from server.");

        } catch (IOException e) {

            System.out.println("Connection Error: " + e.getMessage());

        }

    }
}
