package com.lost.client.controller;

import com.lost.app.App;
import com.lost.shared.world.GameMap;
import com.lost.client.session.GameSession;
import com.lost.client.network.NetworkClient;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.net.InetAddress;

public class HostViewController {

    @FXML
    private TextField ipField;

    @FXML
    private TextField worldNameField;

    @FXML
    private TextField seedField;

    @FXML
    private TextField maxPlayersField;

    @FXML
    public void initialize() {
        try {
            ipField.setText(InetAddress.getLocalHost().getHostAddress());
        } catch (Exception e) {
            ipField.setText("Unknown IP");
        }
    }

    @FXML
    private void onStartServer() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Multiplayer Host");
        alert.setHeaderText("Server is External");
        alert.setContentText(
                "The server is now run externally via Spring Boot REST API. Please start it using 'mvn spring-boot:run'.");
        alert.showAndWait();

        System.out.println("Switching to game view directly for test...");
        // Auto-connect and switch to Game View
        connectClient("localhost");
    }

    @FXML
    private void onBack() {
        try {
            // Navigate back to Main Menu
            // Note: In real app, might want to cache the view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main_menu.fxml"));
            Parent root = loader.load();
            // Get current stage from a node or passed storage
            ipField.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void connectClient(String ip) {
        try {
            NetworkClient client = GameSession.getInstance().getNetworkClient();
            client.setOnMapReceived(() -> {
                Platform.runLater(this::switchToGameView);
            });
            client.connect(ip);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void switchToGameView() {
        try {
            // Close current window or switch scene?
            // Assuming we are in the same Stage
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/game_view.fxml"));
            Parent root = loader.load();

            GameViewController controller = loader.getController();
            controller.setGameMap(GameSession.getInstance().getGameMap());

            worldNameField.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
