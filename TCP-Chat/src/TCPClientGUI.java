
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class TCPClientGUI extends JFrame {

    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;

    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;

    private String username;

    public TCPClientGUI() {

        // Ask for username
        username = JOptionPane.showInputDialog(
                this, "Enter your username:");

        if (username == null || username.trim().isEmpty()) {
            dispose();
            return;
        }

        // Window settings
        setTitle("TCP Chat - " + username);
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Chat area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);

        JScrollPane scrollPane = new JScrollPane(chatArea);

        // Message input
        messageField = new JTextField();
        sendButton = new JButton("Send");

        // Bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        // Add components
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button action
        sendButton.addActionListener(e -> sendMessage());

        // Pressing Enter also sends
        messageField.addActionListener(e -> sendMessage());

        // Connect to server
        connectToServer();

        setVisible(true);
    }

    private void connectToServer() {

        try {

            socket = new Socket("localhost", 5000);

            input = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            output = new PrintWriter(
                    socket.getOutputStream(), true);

            // Send username to server
            output.println(username);

            chatArea.append("Connected to server!\n");

            // Receive messages in a separate thread
            Thread receiver = new Thread(() -> {

                try {

                    String message;

while ((message = input.readLine()) != null) {

    String receivedMessage = message;

    SwingUtilities.invokeLater(() ->
            chatArea.append(receivedMessage + "\n"));
}

                } catch (IOException e) {

                    SwingUtilities.invokeLater(() ->
                            chatArea.append("Disconnected from server.\n"));
                }
            });

            receiver.start();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not connect to server: " + e.getMessage()
            );
        }
    }

    private void sendMessage() {

        String message = messageField.getText().trim();

        if (!message.isEmpty() && output != null) {

            output.println(message);

            messageField.setText("");
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new TCPClientGUI());
    }
}
