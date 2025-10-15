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
import java.net.Socket;

public class ClientController {
    @FXML private TextArea chatArea;
    @FXML private TextField messageField;
    @FXML private Button sendButton;
    @FXML private Label statusLabel;
    @FXML private Label serverInfoLabel;

    private DataInputStream dis;
    private DataOutputStream dos;
    private boolean connected = false;

    @FXML
    public void initialize() {
        sendButton.setDisable(true);
        sendButton.setOnAction(e -> sendMessage());
        messageField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                sendMessage();
            }
        });
        connectToServer();
    }

    // Connect to server
    private void connectToServer() {
        new Thread(() -> {
            try {
                Socket socket = new Socket("localhost", 2003);
                dis = new DataInputStream(socket.getInputStream());
                dos = new DataOutputStream(socket.getOutputStream());

                connected = true;
                updateStatus("Connected to server");
                sendButton.setDisable(false);

                readMessages();

            } catch (IOException e) {
                updateStatus("Connection failed");
            }
        }).start();
    }

    // Read messages from server
    private void readMessages() {
        new Thread(() -> {
            try {
                while (connected) {
                    String msg = dis.readUTF();
                    displayMessage("Server", msg);

                    if (msg.equals("exit")) {
                        connected = false;
                        updateStatus("Server disconnected");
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

    // Send message to server
    private void sendMessage() {
        String msg = messageField.getText().trim();
        if (msg.isEmpty() || !connected) return;

        try {
            dos.writeUTF(msg);
            dos.flush();
            displayMessage("You", msg);
            messageField.clear();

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
        });
    }

    public void sendOnAction(ActionEvent event)throws IOException {
        Socket socket = new Socket("localhost", 2003);
        DataOutputStream=new DataOutputStream(socket.getOutputStream());
        dataOutputStream.writeUTF(txtMessage.getText());
        dataOutputStream.flush();
    }

    public void imageOnAction(ActionEvent actionEvent) {
    }
}
