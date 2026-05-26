package com.lost.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/fxml/login_view.fxml"));

        Scene scene = new Scene(root, 800, 600);

        stage.setScene(scene);
        stage.setTitle("Lost - Coursework: Login");
        stage.setFullScreen(true);
        stage.setFullScreenExitHint(""); // Hide the "Press ESC" message if desired
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
