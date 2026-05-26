package com.lost.client.controller;

import com.lost.client.network.NetworkClient;
import com.lost.client.session.GameSession;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;

public class JoinViewController {

    @FXML
    private TextField ipField;

    @FXML
    private void onConnect() {
        String ip = ipField.getText();
        if (ip != null && !ip.isEmpty()) {
            connectClient(ip);
        }
    }

    @FXML
    private void onBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main_menu.fxml"));
            Parent root = loader.load();
            ipField.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void connectClient(String ip) {
        try {
            com.lost.client.network.NetworkClient client = com.lost.client.session.GameSession.getInstance().getNetworkClient();
            client.setOnMapReceived(() -> {
                javafx.application.Platform.runLater(this::switchToGameView);
            });
            client.connect(ip);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void switchToGameView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/game_view.fxml"));
            Parent root = loader.load();

            com.lost.client.controller.GameViewController controller = loader.getController();
            controller.setGameMap(com.lost.client.session.GameSession.getInstance().getGameMap());

            ipField.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
