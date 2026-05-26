package com.lost.client.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import java.io.IOException;

public class MultiplayerSelectionController {

    @FXML
    private Button backButton;

    @FXML
    private void onHost() {
        navigate("/fxml/host_view.fxml");
    }

    @FXML
    private void onJoin() {
        navigate("/fxml/join_view.fxml");
    }

    @FXML
    private void onBack() {
        navigate("/fxml/main_menu.fxml");
    }

    private void navigate(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            backButton.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
