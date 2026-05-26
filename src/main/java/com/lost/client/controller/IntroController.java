package com.lost.client.controller;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.util.Duration;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class IntroController {

    @FXML
    private ImageView backgroundImage;
    @FXML
    private ImageView portraitImage;
    @FXML
    private Label nameLabel;
    @FXML
    private Label dialogueLabel;
    @FXML
    private Label continueLabel;
    @FXML
    private HBox choicesBox;
    @FXML
    private StackPane transitionOverlay;
    @FXML
    private Label transitionLabel;
    @FXML
    private VBox dialogueBox;

    private List<DialogueLine> script = new ArrayList<>();
    private int currentLineIndex = 0;

    // Images
    private Image jackWorried;
    private Image jackSerious;
    private Image sayidSerious;
    private Image burningPlane;
    private Image nightBonfire;

    @FXML
    public void initialize() {
        // Load images
        try {
            burningPlane = new Image(getClass().getResourceAsStream("/images/burning_plane.jpg"));
            jackWorried = new Image(getClass().getResourceAsStream("/images/jack_worried.png"));
            jackSerious = new Image(getClass().getResourceAsStream("/images/jack_serious.png"));

            // Try explicit or fallback
            if (getClass().getResourceAsStream("/images/night_bonfire.jpg") != null) {
                nightBonfire = new Image(getClass().getResourceAsStream("/images/night_bonfire.jpg"));
            } else {
                nightBonfire = burningPlane; // Fallback
            }

            if (getClass().getResourceAsStream("/images/sayid_serious.png") != null) {
                sayidSerious = new Image(getClass().getResourceAsStream("/images/sayid_serious.png"));
            }

            // Set initial background
            if (burningPlane != null && !burningPlane.isError()) {
                backgroundImage.setImage(burningPlane);
            } else {
                if (getClass().getResourceAsStream("/images/lost_game_background.png") != null) {
                    backgroundImage
                            .setImage(new Image(getClass().getResourceAsStream("/images/lost_game_background.png")));
                }
            }
        } catch (Exception e) {
            System.err.println("Images not found: " + e.getMessage());
        }

        initScript();
        showLine();
    }

    private void initScript() {
        // PART 1: Crash Site
        script.add(new DialogueLine("JACK", "Гей! Ти мене чуєш? Розплющ очі!", "jack_worried"));
        script.add(new DialogueLine("PLAYER", "Що... що сталося? Де ми?", null));
        script.add(new DialogueLine("JACK",
                "Літак розбився. Ми впали на якийсь острів. Я Джек, я лікар. Тобі пощастило, ти цілий.",
                "jack_worried"));
        script.add(new DialogueLine("JACK",
                "Слухай, там багато поранених біля води. Мені потрібна допомога. Ти можеш рухатися?", "jack_serious"));

        // CHOICE POINT
        DialogueLine choiceLine = new DialogueLine("CHOICE", "", null);
        choiceLine.isChoice = true;
        script.add(choiceLine);
    }

    private void initNightScript() {
        script.clear();
        currentLineIndex = 0;

        script.add(new DialogueLine("JACK",
                "Ми перевірили кабіну пілотів. Трансивер розбитий вщент. Ми не можемо подати сигнал.", "jack_serious"));

        script.add(new DialogueLine("SAYID",
                "Якщо ми не можемо викликати допомогу звідси, треба знайти вищу точку. Або джерело прісної води. Наших запасів надовго не вистачить.",
                "sayid_serious"));

        script.add(new DialogueLine("SAYID",
                "Я бачив, що джунглі густішають на півночі. Можливо, там є пагорб або... щось інше.", "sayid_serious"));

        script.add(new DialogueLine("JACK",
                "Саїд правий. Ми не можемо просто сидіти на пляжі.", "jack_serious"));

        script.add(new DialogueLine("JACK",
                "Слухай, ти сьогодні добре впорався з водою. Ти виглядаєш міцним. Піди подивись, що там за деревами. Тільки недалеко. Знайди стежку.",
                "jack_serious"));

        // Use a special marker for end of scene instead of index check
        script.add(new DialogueLine("SYSTEM", "END_SCENE", null));
    }

    @FXML
    private void onNextClick() {
        // Prevent clicking if choices or transition active
        if ((choicesBox != null && choicesBox.isVisible())
                || (transitionOverlay != null && transitionOverlay.isVisible()))
            return;

        currentLineIndex++;
        if (currentLineIndex < script.size()) {
            DialogueLine line = script.get(currentLineIndex);
            if ("END_SCENE".equals(line.text)) {
                startGame();
            } else {
                showLine();
            }
        } else {
            // End of script list (shouldn't happen with END_SCENE marker, but safety net)
        }
    }

    private void showLine() {
        DialogueLine line = script.get(currentLineIndex);

        if (line.isChoice) {
            setupChoices();
            return;
        }

        nameLabel.setText(line.character);
        dialogueLabel.setText(line.text);

        if (choicesBox != null) {
            choicesBox.setVisible(false);
            choicesBox.setManaged(false);
        }

        if (continueLabel != null) {
            continueLabel.setVisible(true);
        }

        // Update Portrait
        if (line.portrait != null && !line.portrait.isEmpty()) {
            if (portraitImage != null) {
                portraitImage.setVisible(true);

                if ("jack_worried".equals(line.portrait)) {
                    portraitImage.setImage(jackWorried);
                } else if ("jack_serious".equals(line.portrait)) {
                    portraitImage.setImage(jackSerious);
                } else if ("sayid_serious".equals(line.portrait)) {
                    if (sayidSerious != null) {
                        portraitImage.setImage(sayidSerious);
                    } else {
                        // Fallback if sayid image missing: just show Jack or hide
                        portraitImage.setImage(jackSerious);
                    }
                } else {
                    portraitImage.setVisible(false);
                }
            }
        } else {
            if (portraitImage != null) {
                portraitImage.setVisible(false);
            }
        }
    }

    private void setupChoices() {
        nameLabel.setText("ВИБІР");
        dialogueLabel.setText("Що відповісти?");
        if (continueLabel != null)
            continueLabel.setVisible(false);

        if (choicesBox != null) {
            choicesBox.getChildren().clear();

            Button btnHelp = new Button("Так, я допоможу.");
            btnHelp.setStyle("-fx-font-size: 14px; -fx-background-color: #ffcc00; -fx-text-fill: black;");
            btnHelp.setOnAction(e -> handleChoice("HELP"));

            Button btnBad = new Button("Мені самому погано...");
            btnBad.setStyle("-fx-font-size: 14px; -fx-background-color: #555; -fx-text-fill: white;");
            btnBad.setOnAction(e -> handleChoice("BAD"));

            choicesBox.getChildren().addAll(btnHelp, btnBad);
            choicesBox.setVisible(true);
            choicesBox.setManaged(true);
        }
    }

    private void handleChoice(String choice) {
        // Reset choices UI
        if (choicesBox != null) {
            choicesBox.setVisible(false);
            choicesBox.setManaged(false);
        }
        if (continueLabel != null)
            continueLabel.setVisible(true);

        // Trigger Night Transition
        startNightTransition();
    }

    private void startNightTransition() {
        if (transitionOverlay == null)
            return;

        transitionOverlay.setVisible(true);
        transitionOverlay.setOpacity(0);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), transitionOverlay);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.setOnFinished(e -> {
            // Wait 3 seconds
            PauseTransition pause = new PauseTransition(Duration.seconds(3));
            pause.setOnFinished(ev -> {
                // Change background and script while black
                if (nightBonfire != null)
                    backgroundImage.setImage(nightBonfire);
                initNightScript();
                showLine();

                // Fade out
                FadeTransition fadeOut = new FadeTransition(Duration.seconds(1), transitionOverlay);
                fadeOut.setFromValue(1);
                fadeOut.setToValue(0);
                fadeOut.setOnFinished(ev2 -> transitionOverlay.setVisible(false));
                fadeOut.play();
            });
            pause.play();
        });
        fadeIn.play();
    }

    private void startGame() {
        try {
            com.lost.client.session.SaveManager.setSeenIntro(true);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/jungle_scene.fxml"));
            Parent root = loader.load();

            backgroundImage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class DialogueLine {
        String character;
        String text;
        String portrait;
        boolean isChoice = false;

        public DialogueLine(String character, String text, String portrait) {
            this.character = character;
            this.text = text;
            this.portrait = portrait;
        }
    }
}
