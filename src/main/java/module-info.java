module org.example.tpchatjavafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires javafx.swing;
    requires webcam.capture;
    exports org.example.tpchatjavafx.client.video to javafx.fxml;
    opens   org.example.tpchatjavafx.client.video to javafx.fxml;
    // allow JavaFX to construct and run your Application
    opens org.example.tpchatjavafx.client to javafx.graphics, javafx.fxml;

    // allow JavaFX FXML loader to access controllers
    opens org.example.tpchatjavafx.client.controller to javafx.fxml;

    // optional: export packages if you want them visible to other modules
    exports org.example.tpchatjavafx.client;
    exports org.example.tpchatjavafx.client.controller;
    exports org.example.tpchatjavafx.server;
    exports org.example.tpchatjavafx.common;
    exports org.example.tpchatjavafx.client.model;
}
