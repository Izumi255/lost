package com.lost.client.controller;

import com.lost.client.network.NetworkClient;
import com.lost.client.session.GameSession;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

public class MainMenuController {

    @FXML
    private Button multiplayerButton;

    @FXML
    public void initialize() {
        // Initialization logic if needed
    }

    @FXML
    public void onPlay() {
        try {
            if (com.lost.client.session.SaveManager.hasSeenIntro()) {
                System.out.println("Play clicked - Skipping Story Mode...");
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/jungle_scene.fxml"));
                Parent root = loader.load();
                multiplayerButton.getScene().setRoot(root);
            } else {
                System.out.println("Play clicked - Starting Story Mode...");
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/intro_view.fxml"));
                Parent root = loader.load();
                multiplayerButton.getScene().setRoot(root);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void connectClient(String ip) {
        try {
            com.lost.client.network.NetworkClient client = com.lost.client.session.GameSession.getInstance()
                    .getNetworkClient();
            client.setOnMapReceived(() -> {
                javafx.application.Platform.runLater(this::switchToGameView);
            });
            client.connect(ip);
        } catch (Exception e) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setContentText("Connection failed: " + e.getMessage());
            alert.show();
            e.printStackTrace();
        }
    }

    private void switchToGameView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/game_view.fxml"));
            Parent root = loader.load();

            com.lost.client.controller.GameViewController controller = loader.getController();
            controller.setGameMap(com.lost.client.session.GameSession.getInstance().getGameMap());

            multiplayerButton.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onMultiplayer() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/multiplayer_selection.fxml"));
            Parent root = loader.load();
            multiplayerButton.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onSettings() {
        System.out.println("Settings clicked");
    }

    @FXML
    public void onExit() {
        Platform.exit();
        System.exit(0);
    }
}
