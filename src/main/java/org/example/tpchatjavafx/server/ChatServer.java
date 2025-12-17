package org.example.tpchatjavafx.server;

import org.example.tpchatjavafx.client.model.ChatMessage;
import org.example.tpchatjavafx.common.MessageType;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class ChatServer {

    // Map des clients connectés : username -> ClientHandler
    static final Map<String, ClientHandler> clients = Collections.synchronizedMap(new HashMap<>());

    // Map des groupes : groupId -> ensemble de ClientHandlers
    static final Map<String, Set<ClientHandler>> groups = Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) {
        int port = 5555; // port du serveur

        System.out.println("Chat server starting on port " + port + " ...");

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                // Attendre qu’un client se connecte
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket.getRemoteSocketAddress());

                // Créer un handler pour gérer ce client
                ClientHandler handler = new ClientHandler(socket);

                // Lancer le handler dans un nouveau thread
                Thread t = new Thread(handler);
                t.start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Enregistrer un client dans la map des clients
    static void registerClient(String username, ClientHandler handler) {
        synchronized (clients) {
            clients.put(username, handler);
        }
        System.out.println("Registered user: " + username);
    }

    // Retirer un client (déconnexion)
    static void removeClient(String username) {
        if (username == null) return;

        synchronized (clients) {
            clients.remove(username);
        }

        // Retirer le client de tous les groupes
        synchronized (groups) {
            for (Set<ClientHandler> handlers : groups.values()) {
                handlers.removeIf(h -> username.equals(h.getUsername()));
            }
        }
        System.out.println("User disconnected: " + username);
    }

    // Gérer les messages reçus d’un client
    static void handleMessage(ChatMessage msg, ClientHandler fromHandler) {
        if (msg == null) return;

        switch (msg.getType()) {

            case REGISTER:
                // Lors de l'inscription, stocker le handler du client
                fromHandler.setUsername(msg.getFrom());
                registerClient(msg.getFrom(), fromHandler);

                // Confirmer l'enregistrement au client
                fromHandler.send(new ChatMessage(
                        MessageType.SYSTEM,
                        "SERVER",
                        msg.getFrom(),
                        null,
                        "Registered as " + msg.getFrom() + " with host/port " + msg.getContent()
                ));
                break;

            case PRIVATE:
                handlePrivate(msg); // message privé texte
                break;

            case JOIN_GROUP:
                handleJoinGroup(msg, fromHandler); // rejoindre un groupe
                break;

            case GROUP:
                handleGroupMessage(msg); // message de groupe
                break;

            // fichiers/audio/images en privé
            case PRIVATE_AUDIO:
            case PRIVATE_IMAGE:
            case PRIVATE_FILE:
                handlePrivate(msg);
                break;

            // fichiers/audio/images dans un groupe
            case GROUP_AUDIO:
            case GROUP_IMAGE:
            case GROUP_FILE:
                handleGroupMessage(msg);
                break;

            // 🎥 Appels vidéo
            case VIDEO_CALL_REQUEST:
            case VIDEO_CALL_ACCEPT:
            case VIDEO_CALL_REJECT:
            case VIDEO_CALL_END:
            case VIDEO_FRAME:
                forwardToTarget(msg);
                break;

            // 🎧 Appels vocaux
            case VOICE_CALL_REQUEST:
            case VOICE_CALL_ACCEPT:
            case VOICE_CALL_REJECT:
            case VOICE_CALL_END:
            case VOICE_FRAME:
                forwardToTarget(msg);
                break;

            default:
                // Type inconnu
                fromHandler.send(new ChatMessage(
                        MessageType.SYSTEM,
                        "SERVER",
                        msg.getFrom(),
                        null,
                        "Unknown message type: " + msg.getType()
                ));
        }
    }

    // Transmettre un message directement au destinataire
    private static void forwardToTarget(ChatMessage msg) {
        ClientHandler dest;
        synchronized (clients) {
            dest = clients.get(msg.getTo());
        }
        if (dest != null) {
            dest.send(msg);
        }
    }

    // Gérer un message privé
    private static void handlePrivate(ChatMessage msg) {
        String targetUser = msg.getTo();
        ClientHandler target;
        synchronized (clients) {
            target = clients.get(targetUser);
        }

        if (target != null) {
            target.send(msg); // envoyer le message au destinataire
        } else {
            // si le destinataire n’est pas connecté, informer l’expéditeur
            ClientHandler sender;
            synchronized (clients) {
                sender = clients.get(msg.getFrom());
            }
            if (sender != null) {
                sender.send(new ChatMessage(
                        MessageType.SYSTEM,
                        "SERVER",
                        msg.getFrom(),
                        null,
                        "User '" + targetUser + "' is not connected."
                ));
            }
        }
    }

    // Ajouter un client à un groupe
    private static void handleJoinGroup(ChatMessage msg, ClientHandler handler) {
        String groupId = msg.getGroupId();
        if (groupId == null || groupId.isEmpty()) return;

        synchronized (groups) {
            groups.computeIfAbsent(groupId, k -> Collections.synchronizedSet(new HashSet<>())).add(handler);
        }

        // Confirmer au client qu’il a rejoint le groupe
        handler.send(new ChatMessage(
                MessageType.SYSTEM,
                "SERVER",
                handler.getUsername(),
                groupId,
                "Joined group " + groupId
        ));
    }

    // Envoyer un message à tous les membres d’un groupe
    private static void handleGroupMessage(ChatMessage msg) {
        String groupId = msg.getGroupId();
        if (groupId == null) return;

        Set<ClientHandler> handlers;
        synchronized (groups) {
            handlers = groups.get(groupId);
        }

        if (handlers == null) {
            // informer l’expéditeur si le groupe n’existe pas
            ClientHandler sender;
            synchronized (clients) {
                sender = clients.get(msg.getFrom());
            }
            if (sender != null) {
                sender.send(new ChatMessage(
                        MessageType.SYSTEM,
                        "SERVER",
                        msg.getFrom(),
                        groupId,
                        "Group '" + groupId + "' does not exist. Join it first."
                ));
            }
            return;
        }

        // envoyer le message à tous les membres du groupe
        synchronized (handlers) {
            for (ClientHandler ch : handlers) {
                ch.send(msg);
            }
        }
    }
}
