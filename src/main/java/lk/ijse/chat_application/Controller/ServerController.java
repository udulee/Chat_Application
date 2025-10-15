package lk.ijse.chat_application.Controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerController {
    @FXML
    private TextArea chatArea;
    @FXML private TextField msgField;
    @FXML private Button sendButton;
    @FXML private Label statusLabel;
    @FXML private Label clientInfoLabel;

    private DataInputStream dis;
    private DataOutputStream dos;
    private boolean connected = false;

    @FXML
    public void initialize() {
        sendButton.setDisable(true);
        sendButton.setOnAction(e -> sendMessage());
        msgField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                sendMessage();
            }
        });
        startServer();
    }

    // Start server and wait for client
    private void startServer() {
        new Thread(() -> {
            try {
                ServerSocket serverSocket = new ServerSocket(2003);
                updateStatus("Server started on port 2003");

                Socket clientSocket = serverSocket.accept();
                connected = true;

                dis = new DataInputStream(clientSocket.getInputStream());
                dos = new DataOutputStream(clientSocket.getOutputStream());

                String clientIP = clientSocket.getInetAddress().getHostAddress();
                updateStatus("Client connected: " + clientIP);
                sendButton.setDisable(false);

                readMessages();

            } catch (IOException e) {
                updateStatus("Error: " + e.getMessage());
            }
        }).start();
    }

    // Read messages from client
    private void readMessages() {
        new Thread(() -> {
            try {
                while (connected) {
                    String msg = dis.readUTF();
                    displayMessage("Client", msg);

                    if (msg.equals("exit")) {
                        connected = false;
                        updateStatus("Client disconnected");
                        sendButton.setDisable(true);
                        break;
                    }
                }
            } catch (IOException e) {
                connected = false;
                updateStatus("Connection lost");
                sendButton.setDisable(true);
            }
        }).start();
    }

    // Send message to client
    private void sendMessage() {
        String msg = msgField.getText().trim();
        if (msg.isEmpty() || !connected) return;

        try {
            dos.writeUTF(msg);
            dos.flush();
            displayMessage("You", msg);
            msgField.clear();

            if (msg.equals("exit")) {
                connected = false;
                updateStatus("You disconnected");
                sendButton.setDisable(true);
            }
        } catch (IOException e) {
            displayMessage("Error", "Failed to send");
            connected = false;
            sendButton.setDisable(true);
        }
    }

    // Display message in chat area
    private void displayMessage(String sender, String message) {
        Platform.runLater(() -> {
            chatArea.appendText(sender + ": " + message + "\n");
            chatArea.setScrollTop(Double.MAX_VALUE);
        });
    }

    // Update status label
    private void updateStatus(String status) {
        Platform.runLater(() -> {
            statusLabel.setText("Status: " + status);
            if (status.contains("Client connected")) {
                clientInfoLabel.setText("Client: Connected");
            } else if (status.contains("disconnected")) {
                clientInfoLabel.setText("Client: Not connected");
            }
        });
    }

    public void sendOnAction(ActionEvent actionEvent) {
    }

    public void imageOnAction(ActionEvent actionEvent) {
    }
}
