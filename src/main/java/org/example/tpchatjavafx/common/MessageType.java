package org.example.tpchatjavafx.common;

/**
 * Enumération représentant tous les types de messages possibles dans le chat.
 * Cela permet au serveur et au client de savoir comment traiter chaque message.
 */
public enum MessageType {

    // ---- Connection / système ----
    REGISTER,   // client -> server : s'inscrire ou se connecter (envoi du nom d'utilisateur, etc.)
    SYSTEM,     // server -> client : messages informatifs du serveur (ex : "utilisateur X a rejoint")

    // ---- Text chat ----
    PRIVATE,    // message privé 1-à-1 entre deux utilisateurs
    GROUP,      // message envoyé à un groupe
    JOIN_GROUP, // rejoindre ou créer un groupe

    // ---- Messages médias ----
    PRIVATE_AUDIO,  // audio envoyé en privé
    GROUP_AUDIO,    // audio envoyé à un groupe

    PRIVATE_IMAGE,  // image envoyée en privé
    GROUP_IMAGE,    // image envoyée à un groupe

    // ---- Transfert de fichiers générique ----
    PRIVATE_FILE,   // tout fichier envoyé en chat privé
    GROUP_FILE,     // tout fichier envoyé à un groupe

    // ---- Appel vidéo ----
    VIDEO_CALL_REQUEST,  // A -> B : "Veux-tu faire un appel vidéo ?"
    VIDEO_CALL_ACCEPT,   // B -> A : "Oui, j'accepte l'appel vidéo"
    VIDEO_CALL_REJECT,   // B -> A : "Non, je refuse l'appel vidéo"
    VIDEO_CALL_END,      // soit A ou B termine l'appel
    VIDEO_FRAME,         // frame vidéo brute (tableau de bytes)

    // ---- Appel vocal ----
    VOICE_CALL_REQUEST,  // A -> B : "Veux-tu faire un appel vocal ?"
    VOICE_CALL_ACCEPT,   // B -> A : "Oui, j'accepte l'appel vocal"
    VOICE_CALL_REJECT,   // B -> A : "Non, je refuse l'appel vocal"
    VOICE_CALL_END,      // soit A ou B termine l'appel vocal
    VOICE_FRAME          // frame audio brute pour appel vocal en direct
}
