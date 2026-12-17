
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class TCPServerGUI extends JFrame {

    private static final int PORT = 5000;

    private JTextArea logArea;
    private DefaultListModel<String> clientListModel;

    private static TCPServerGUI instance;

    public TCPServerGUI() {

        instance = this;

        // Window settings
        setTitle("TCP Chat Server Dashboard");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Server activity area
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);

        JScrollPane logScroll = new JScrollPane(logArea);

        // Connected clients list
        clientListModel = new DefaultListModel<>();

        JList<String> clientList = new JList<>(clientListModel);

        JScrollPane clientScroll = new JScrollPane(clientList);

        // Panels
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.add(new JLabel("Server Activity"), BorderLayout.NORTH);
        logPanel.add(logScroll, BorderLayout.CENTER);

        JPanel clientPanel = new JPanel(new BorderLayout());
        clientPanel.add(new JLabel("Connected Clients"), BorderLayout.NORTH);
        clientPanel.add(clientScroll, BorderLayout.CENTER);

        // Main layout
        add(logPanel, BorderLayout.CENTER);
        add(clientPanel, BorderLayout.EAST);

        // Start server
        setVisible(true);

        startServer();
    }

    // Start accepting clients
    private void startServer() {

        Thread serverThread = new Thread(() -> {

            try (ServerSocket serverSocket = new ServerSocket(PORT)) {

                log("TCP Server Started!");
                log("Waiting for clients...");
                log("Port: " + PORT);

                while (true) {

                    Socket clientSocket = serverSocket.accept();

                    log("New connection from: " +
                            clientSocket.getInetAddress().getHostAddress());

                    ClientHandler handler =
                            new ClientHandler(clientSocket);

                    Thread clientThread = new Thread(handler);

                    clientThread.start();
                }

            } catch (IOException e) {

                log("Server Error: " + e.getMessage());
            }
        });

        serverThread.start();
    }

    // Display a message in the activity area
    public static void log(String message) {

        if (instance != null) {

            SwingUtilities.invokeLater(() ->
                    instance.logArea.append(message + "\n"));
        }
    }

    // Add a connected client
    public static void addClient(String username, String ip) {

        if (instance != null) {

            SwingUtilities.invokeLater(() ->
                    instance.clientListModel.addElement(
                            username + " - " + ip));
        }
    }

    // Remove a disconnected client
    public static void removeClient(String username, String ip) {

        if (instance != null) {

            SwingUtilities.invokeLater(() ->
                    instance.clientListModel.removeElement(
                            username + " - " + ip));
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new TCPServerGUI());
    }
}
