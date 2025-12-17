package org.example.tpchatjavafx.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class ChatClientApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        showProfileView();
    }

    public static void showProfileView() throws Exception {
        // 1) find FXML
        URL fxml = ChatClientApp.class.getResource("/fxml/profile-view.fxml");
        if (fxml == null) {
            throw new IllegalStateException("Cannot find /fxml/profile-view.fxml on classpath");
        }

        FXMLLoader loader = new FXMLLoader(fxml);

        Scene scene = new Scene(loader.load());

        // 2) CSS
        URL css = ChatClientApp.class.getResource("/css/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        primaryStage.setTitle("Chat - Profile");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void showMainChatView(NetworkClient networkClient, String username) throws Exception {
        URL fxml = ChatClientApp.class.getResource("/fxml/main-chat-view.fxml");
        if (fxml == null) {
            throw new IllegalStateException("Cannot find /fxml/main-chat-view.fxml on classpath");
        }

        FXMLLoader loader = new FXMLLoader(fxml);
        Scene scene = new Scene(loader.load());

        URL css = ChatClientApp.class.getResource("/css/styles.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        primaryStage.setTitle("Chat - " + username);
        primaryStage.setScene(scene);
        primaryStage.show();

        org.example.tpchatjavafx.client.controller.MainChatController controller = loader.getController();
        controller.init(networkClient, username);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
