package org.example.tpchatjavafx.client;

import javafx.application.Platform;
import org.example.tpchatjavafx.client.model.ChatMessage;
import org.example.tpchatjavafx.common.MessageType;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class NetworkClient {

    private final String serverHost; // Adresse du serveur
    private final int serverPort;    // Port du serveur
    private Socket socket;           // La connexion TCP
    private BufferedReader in;       // Pour lire les messages reçus
    private PrintWriter out;         // Pour envoyer des messages
    private String username;         // Nom d'utilisateur connecté

    // Callback pour mettre à jour l'interface quand un message arrive
    private Consumer<ChatMessage> onMessageReceived;

    // Constructeur : définit l'adresse et le port du serveur
    public NetworkClient(String serverHost, int serverPort) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
    }

    // Permet de définir ce qu'on fait quand un message est reçu
    public void setOnMessageReceived(Consumer<ChatMessage> onMessageReceived) {
        this.onMessageReceived = onMessageReceived;
    }

    // Connexion au serveur
    public void connect(String username, String userHost, int userPort) throws IOException {
        this.username = username;

        // Crée la socket TCP pour se connecter au serveur
        socket = new Socket(serverHost, serverPort);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

        // Envoie un message REGISTER pour s'enregistrer sur le serveur
        ChatMessage registerMsg = new ChatMessage(
                MessageType.REGISTER,
                username,
                null,
                null,
                userHost + ":" + userPort
        );
        send(registerMsg);

        // Thread pour lire les messages en continu
        Thread t = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    ChatMessage msg = ChatMessage.deserialize(line); // Convertit le message reçu en objet
                    if (msg != null && onMessageReceived != null) {
                        // Met à jour l'UI JavaFX dans le thread principal
                        Platform.runLater(() -> onMessageReceived.accept(msg));
                    }
                }
            } catch (IOException e) {
                // La connexion a été fermée
            }
        });
        t.setDaemon(true); // Thread en arrière-plan
        t.start();
    }

    // Envoie un message au serveur
    public void send(ChatMessage msg) {
        if (out != null) {
            out.println(msg.serialize()); // Convertit le message en texte
            out.flush();
        }
    }

    public String getUsername() {
        return username;
    }

    // Ferme la connexion au serveur
    public void close() {
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {
            // ignore
        }
    }
}
