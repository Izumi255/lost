package com.lost.client.controller;

import com.lost.client.network.NetworkClient;
import com.lost.client.session.GameSession;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField serverIpField;
    @FXML private Label statusLabel;
    @FXML private Button loginBtn;
    @FXML private Button regShowBtn;
    @FXML private VBox authBox;

    // For Registration
    @FXML private TextField regUsernameField;
    @FXML private PasswordField regPasswordField;
    @FXML private TextField regEmailField;
    @FXML private TextField regServerIpField;
    @FXML private Label regStatusLabel;
    @FXML private VBox regBox;

    private NetworkClient getClient() {
        return GameSession.getInstance().getNetworkClient();
    }

    @FXML
    public void initialize() {
        String savedIp = getClient().getServerAddress();
        if (serverIpField != null) {
            serverIpField.setText(savedIp);
        }
        if (regServerIpField != null) {
            regServerIpField.setText(savedIp);
        }

        // Keep them synchronized
        if (serverIpField != null && regServerIpField != null) {
            serverIpField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!regServerIpField.getText().equals(newVal)) {
                    regServerIpField.setText(newVal);
                }
            });
            regServerIpField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!serverIpField.getText().equals(newVal)) {
                    serverIpField.setText(newVal);
                }
            });
        }
    }

    @FXML
    public void onLogin() {
        String user = usernameField.getText();
        String pass = passwordField.getText();
        String ip = serverIpField != null ? serverIpField.getText() : "localhost";

        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Введіть логін та пароль!");
            return;
        }

        statusLabel.setText("Підключення...");
        statusLabel.setStyle("-fx-text-fill: yellow;");

        // Set the server IP dynamically
        getClient().setServerAddress(ip);

        // Run network call off FX thread
        new Thread(() -> {
            boolean success = getClient().login(user, pass);
            Platform.runLater(() -> {
                if (success) {
                    statusLabel.setText("Успішно!");
                    statusLabel.setStyle("-fx-text-fill: #00ff00;");
                    goToMainMenu();
                } else {
                    statusLabel.setText("Помилка логіну. Перевірте сервер.");
                    statusLabel.setStyle("-fx-text-fill: #ff3333;");
                }
            });
        }).start();
    }

    @FXML
    public void onShowRegister() {
        authBox.setVisible(false);
        authBox.setManaged(false);
        regBox.setVisible(true);
        regBox.setManaged(true);
    }

    @FXML
    public void onCancelRegister() {
        regBox.setVisible(false);
        regBox.setManaged(false);
        authBox.setVisible(true);
        authBox.setManaged(true);
        regStatusLabel.setText("");
    }

    @FXML
    public void onRegister() {
        String user = regUsernameField.getText();
        String pass = regPasswordField.getText();
        String mail = regEmailField.getText();
        String ip = regServerIpField != null ? regServerIpField.getText() : "localhost";

        if (user.isEmpty() || pass.isEmpty()) {
            regStatusLabel.setText("Логін і пароль обов'язкові!");
            return;
        }

        regStatusLabel.setText("Реєстрація...");
        regStatusLabel.setStyle("-fx-text-fill: yellow;");

        // Set the server IP dynamically
        getClient().setServerAddress(ip);

        new Thread(() -> {
            boolean success = getClient().register(user, pass, mail);
            Platform.runLater(() -> {
                if (success) {
                    regStatusLabel.setText("Успішно! Тепер увійдіть.");
                    regStatusLabel.setStyle("-fx-text-fill: #00ff00;");
                    onCancelRegister(); // back to login
                    usernameField.setText(user);
                    passwordField.setText("");
                } else {
                    regStatusLabel.setText("Помилка реєстрації. Користувач вже існує?");
                    regStatusLabel.setStyle("-fx-text-fill: #ff3333;");
                }
            });
        }).start();
    }

    private void goToMainMenu() {
        try {
            com.lost.client.view.MainMenuView root = new com.lost.client.view.MainMenuView();
            authBox.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
