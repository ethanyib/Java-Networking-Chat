
import java.io.*;
import java.net.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientHandler implements Runnable {

    // Store all connected clients
    private static final CopyOnWriteArrayList<ClientHandler> clients =
            new CopyOnWriteArrayList<>();

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private String username;
    private String clientIP;

    // Constructor
    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.clientIP = socket.getInetAddress().getHostAddress();
    }

    // Handle communication with one client
    @Override
    public void run() {

        try {

            // Create input and output streams
            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            output = new PrintWriter(socket.getOutputStream(), true);

            // Receive username first
            username = input.readLine();

            if (username == null || username.trim().isEmpty()) {
                return;
            }

            // Register this client
            clients.add(this);

            TCPServerGUI.log(username + " connected from " + clientIP);

            TCPServerGUI.addClient(username, clientIP);

            broadcast(username + " joined the chat!");

            // Receive messages continuously
            String message;

            while ((message = input.readLine()) != null) {

                String formattedMessage = username + ": " + message;

                TCPServerGUI.log(formattedMessage);

                broadcast(formattedMessage);
            }

        } catch (IOException e) {

            System.out.println(username + " disconnected.");

        } finally {

    // Remove disconnected client
    clients.remove(this);

    if (username != null) {

        TCPServerGUI.removeClient(username, clientIP);

        TCPServerGUI.log(username + " disconnected.");

        broadcast(username + " left the chat!");
    }

    try {
        socket.close();
    } catch (IOException e) {
        System.out.println("Error closing client socket.");
    }
}
    }

    // Send a message to all connected clients
    private static void broadcast(String message) {

        for (ClientHandler client : clients) {
            client.output.println(message);
        }
    }
}
