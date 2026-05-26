package com.lost.client.view;

import com.lost.client.session.SaveManager;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import javafx.animation.ScaleTransition;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;

import java.io.IOException;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import java.io.File;
import java.net.URL;

public class MainMenuView extends StackPane {

    private HBox menuBox;
    private VBox optionsPanel;
    private MediaPlayer musicPlayer;

    public MainMenuView() {
        // 1. Setup Background Video using MediaView
        URL resourceUrl = getClass().getResource("/assets/background.mp4");
        if (resourceUrl != null) {
            Media media = new Media(resourceUrl.toString());
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Standard Loop
            
            MediaView mediaView = new MediaView(mediaPlayer);
            
            // Make the video stretch to fill the entire StackPane
            mediaView.fitWidthProperty().bind(this.widthProperty());
            mediaView.fitHeightProperty().bind(this.heightProperty());
            mediaView.setPreserveRatio(false); // Stretch to fill without black bars
            
            getChildren().add(mediaView);
            mediaPlayer.play();
        } else {
            System.err.println("Could not find background.mp4, please ensure it's in src/main/resources/assets/");
        }

        // 1b. Setup Background Music
        URL musicUrl = getClass().getResource("/assets/music/lofi hip.mp3");
        if (musicUrl != null) {
            Media musicMedia = new Media(musicUrl.toString());
            musicPlayer = new MediaPlayer(musicMedia);
            musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            musicPlayer.setVolume(0.7); // 70% volume by default
            musicPlayer.play();
        } else {
            System.err.println("Could not find lofi hip.mp3 in assets/music/");
        }

        // 2. Add Dark Overlay for better contrast
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(10, 15, 12, 0.2);"); 

        // 3. Create Main Buttons Container (Horizontal)
        menuBox = new HBox(40); // Spacing between buttons
        menuBox.setAlignment(Pos.BOTTOM_CENTER);
        menuBox.setPadding(new Insets(0, 0, 50, 0)); // Padding from the bottom

        Button btnNewGame = createTextButton("NEW GAME");
        btnNewGame.setOnAction(e -> onNewGame());

        Button btnContinue = createTextButton("CONTINUE");
        btnContinue.setOnAction(e -> onContinue());

        Button btnOptions = createTextButton("OPTIONS");
        btnOptions.setOnAction(e -> showOptions());

        Button btnQuit = createTextButton("QUIT");
        btnQuit.setOnAction(e -> onExit());

        menuBox.getChildren().addAll(btnNewGame, btnContinue, btnOptions, btnQuit);
        
        // --- Awesome Entrance Animation ---
        menuBox.setOpacity(0);
        menuBox.setTranslateY(20);
        
        FadeTransition ftMenuIn = new FadeTransition(Duration.millis(1200), menuBox);
        ftMenuIn.setFromValue(0);
        ftMenuIn.setToValue(1);
        ftMenuIn.setDelay(Duration.millis(600)); // Wait a bit before showing buttons
        ftMenuIn.play();
        
        TranslateTransition ttMenuIn = new TranslateTransition(Duration.millis(1200), menuBox);
        ttMenuIn.setFromY(20);
        ttMenuIn.setToY(0);
        ttMenuIn.setDelay(Duration.millis(600));
        ttMenuIn.play();
        // ----------------------------------
        
        // 4. Create "Cool" Options Panel
        createOptionsPanel();
        
        getChildren().addAll(overlay, menuBox, optionsPanel);
    }

    private void createOptionsPanel() {
        optionsPanel = new VBox(30);
        optionsPanel.setAlignment(Pos.CENTER);
        optionsPanel.setMaxSize(500, 400);
        
        // Glassmorphism style for the options panel
        optionsPanel.setStyle(
            "-fx-background-color: rgba(0, 0, 0, 0.8);" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: rgba(255, 255, 255, 0.3);" +
            "-fx-border-radius: 15;" +
            "-fx-border-width: 2;" +
            "-fx-padding: 40;"
        );
        
        DropShadow panelShadow = new DropShadow();
        panelShadow.setColor(Color.BLACK);
        panelShadow.setRadius(25);
        optionsPanel.setEffect(panelShadow);

        Label title = new Label("OPTIONS");
        title.setTextFill(Color.WHITE);
        title.setFont(loadRetroFont(32));
        
        // Volume Slider
        VBox volumeBox = new VBox(15);
        volumeBox.setAlignment(Pos.CENTER);
        Label volLabel = new Label("MASTER VOLUME");
        volLabel.setTextFill(Color.LIGHTGRAY);
        volLabel.setFont(loadRetroFont(14));
        
        Slider volSlider = new Slider(0, 100, 50);
        volSlider.setStyle("-fx-control-inner-background: #444; -fx-cursor: hand;");
        volumeBox.getChildren().addAll(volLabel, volSlider);
        
        // Music Slider
        VBox musicBox = new VBox(15);
        musicBox.setAlignment(Pos.CENTER);
        Label musicLabel = new Label("MUSIC VOLUME");
        musicLabel.setTextFill(Color.LIGHTGRAY);
        musicLabel.setFont(loadRetroFont(14));
        
        Slider musicSlider = new Slider(0, 100, 70);
        musicSlider.setStyle("-fx-control-inner-background: #444; -fx-cursor: hand;");
        // Bind slider to actual music player volume
        if (musicPlayer != null) {
            musicPlayer.volumeProperty().bind(musicSlider.valueProperty().divide(100.0));
        }
        musicBox.getChildren().addAll(musicLabel, musicSlider);

        Button btnBack = createTextButton("BACK");
        btnBack.setOnAction(e -> hideOptions());
        
        optionsPanel.getChildren().addAll(title, volumeBox, musicBox, btnBack);
        
        // Initially hidden
        optionsPanel.setOpacity(0);
        optionsPanel.setVisible(false);
        optionsPanel.setTranslateY(50); // For a slide-up effect
    }
    
    private void showOptions() {
        optionsPanel.setVisible(true);
        
        // Fade out main menu
        FadeTransition ftMenu = new FadeTransition(Duration.millis(300), menuBox);
        ftMenu.setToValue(0);
        ftMenu.setOnFinished(e -> menuBox.setVisible(false));
        ftMenu.play();
        
        // Fade in options
        FadeTransition ftOptions = new FadeTransition(Duration.millis(300), optionsPanel);
        ftOptions.setToValue(1);
        ftOptions.play();
        
        // Slide up options slightly
        TranslateTransition ttOptions = new TranslateTransition(Duration.millis(300), optionsPanel);
        ttOptions.setToY(0);
        ttOptions.play();
    }
    
    private void hideOptions() {
        menuBox.setVisible(true);
        
        // Fade in main menu
        FadeTransition ftMenu = new FadeTransition(Duration.millis(300), menuBox);
        ftMenu.setToValue(1);
        ftMenu.play();
        
        // Fade out options
        FadeTransition ftOptions = new FadeTransition(Duration.millis(300), optionsPanel);
        ftOptions.setToValue(0);
        ftOptions.setOnFinished(e -> optionsPanel.setVisible(false));
        ftOptions.play();
        
        // Slide down options slightly
        TranslateTransition ttOptions = new TranslateTransition(Duration.millis(300), optionsPanel);
        ttOptions.setToY(50);
        ttOptions.play();
    }
    
    private Font loadRetroFont(double size) {
        Font f = Font.loadFont(getClass().getResourceAsStream("/assets/fonts/PressStart2P-Regular.ttf"), size);
        return f != null ? f : Font.font("Courier New", FontWeight.BOLD, size);
    }

    private Button createTextButton(String text) {
        Button btn = new Button(text);
        
        btn.setFont(loadRetroFont(24));
        btn.setTextFill(Color.WHITE);
        
        // Transparent background, no borders
        String baseStyle = "-fx-background-color: transparent; -fx-cursor: hand;";
        btn.setStyle(baseStyle);

        // Strong text shadow instead of a background box
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.BLACK);
        shadow.setRadius(5);
        shadow.setSpread(0.7);
        shadow.setOffsetX(2);
        shadow.setOffsetY(2);
        btn.setEffect(shadow);

        // Hover animations
        btn.setOnMouseEntered(e -> {
            btn.setTextFill(Color.rgb(200, 200, 200));
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.1);
            st.setToY(1.1);
            st.play();
        });

        btn.setOnMouseExited(e -> {
            btn.setTextFill(Color.WHITE);
            ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return btn;
    }

    private void onNewGame() {
        try {
            System.out.println("New Game clicked - Starting Story Mode...");
            navigate("/fxml/intro_view.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void onContinue() {
        try {
            System.out.println("Continue clicked...");
            navigate("/fxml/jungle_scene.fxml"); // OR multiplayer_selection.fxml depending on context
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void onExit() {
        Platform.exit();
        System.exit(0);
    }

    private void navigate(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        Parent root = loader.load();
        getScene().setRoot(root);
    }
}
