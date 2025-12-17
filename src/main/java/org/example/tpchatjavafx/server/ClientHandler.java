package org.example.tpchatjavafx.server;

import org.example.tpchatjavafx.client.model.ChatMessage;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;        // La connexion réseau avec le client
    private BufferedReader in;          // Pour lire les messages du client
    private PrintWriter out;            // Pour envoyer des messages au client
    private String username;            // Nom d'utilisateur du client

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // Envoyer un message au client
    public void send(ChatMessage msg) {
        if (out != null) {
            out.println(msg.serialize()); // Convertit l'objet ChatMessage en chaîne
            out.flush();                 // Assure l'envoi immédiat
        }
    }

    @Override
    public void run() {
        try {
            // Créer les flux de lecture/écriture
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

            String line;
            // Boucle pour lire les messages envoyés par le client
            while ((line = in.readLine()) != null) {
                ChatMessage msg = ChatMessage.deserialize(line); // Convertit la chaîne en objet ChatMessage
                ChatServer.handleMessage(msg, this);            // Transmet le message au serveur
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        } finally {
            // Le client se déconnecte : le retirer du serveur
            ChatServer.removeClient(username);
            try {
                socket.close(); // Fermer la connexion
            } catch (IOException e) {
                // Ignorer les erreurs lors de la fermeture
            }
        }
    }
}
