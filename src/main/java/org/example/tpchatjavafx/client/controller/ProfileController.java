package org.example.tpchatjavafx.client.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.tpchatjavafx.client.ChatClientApp;
import org.example.tpchatjavafx.client.NetworkClient;

    public class ProfileController {

        @FXML private TextField usernameField;
        @FXML private TextField userHostField;
        @FXML private TextField userPortField;
        @FXML private TextField serverHostField;
        @FXML private TextField serverPortField;
        @FXML private Label errorLabel;

        @FXML
        private void initialize() {
            // Default values (local dev)
            userHostField.setText("127.0.0.1");
            userPortField.setText("6000");
            serverHostField.setText("127.0.0.1");
            serverPortField.setText("5555");
        }

        @FXML
        private void onConnect(ActionEvent event) {
            String username = usernameField.getText().trim();
            String userHost = userHostField.getText().trim();
            String userPortStr = userPortField.getText().trim();
            String serverHost = serverHostField.getText().trim();
            String serverPortStr = serverPortField.getText().trim();

            if (username.isEmpty() || userHost.isEmpty() || userPortStr.isEmpty()
                    || serverHost.isEmpty() || serverPortStr.isEmpty()) {
                errorLabel.setText("All fields are required.");
                return;
            }

            int userPort;
            int serverPort;
            try {
                userPort = Integer.parseInt(userPortStr);
                serverPort = Integer.parseInt(serverPortStr);
            } catch (NumberFormatException e) {
                errorLabel.setText("Ports must be valid numbers.");
                return;
            }

            try {
                NetworkClient networkClient = new NetworkClient(serverHost, serverPort);
                networkClient.connect(username, userHost, userPort);
                ChatClientApp.showMainChatView(networkClient, username);
            } catch (Exception e) {
                e.printStackTrace();
                errorLabel.setText("Cannot connect to server: " + e.getMessage());
            }
        }
    }


