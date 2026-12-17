
import java.io.*;
import java.net.*;

public class TCPServer {

    private static final int PORT = 5000;

    public static void main(String[] args) {

        try {

            // Create server socket
            ServerSocket serverSocket = new ServerSocket(PORT);

            System.out.println("TCP Server Started!");
            System.out.println("Waiting for clients...");
            System.out.println("Port: " + PORT);

            // Accept clients continuously
            while (true) {

                Socket clientSocket = serverSocket.accept();

                // Display client IP
                System.out.println(
                    "New connection from: " +
                    clientSocket.getInetAddress().getHostAddress()
                );

                // Create a handler for this client
                ClientHandler handler =
                        new ClientHandler(clientSocket);

                // Start a separate thread
                Thread thread = new Thread(handler);

                thread.start();
            }

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());

        }
    }
}
