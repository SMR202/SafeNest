package com.example.controller;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;

public class SplashController {

    @FXML
    private StackPane logoContainer;

    @FXML
    private FontAwesomeIconView shieldIcon;

    @FXML
    private VBox brandContainer;

    @FXML
    private ProgressIndicator loadingIndicator;

    private Stage stage;

    @FXML
    public void initialize() {
        System.out.println("Splash screen initialized");
        startAnimations();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void startAnimations() {
        System.out.println("Starting animations");
        // Logo fade in and scale animation
        FadeTransition logoFade = new FadeTransition(Duration.millis(600), logoContainer);
        logoFade.setFromValue(0);
        logoFade.setToValue(1);

        ScaleTransition logoScale = new ScaleTransition(Duration.millis(600), logoContainer);
        logoScale.setFromX(0.5);
        logoScale.setFromY(0.5);
        logoScale.setToX(1.0);
        logoScale.setToY(1.0);

        // Brand name fade in
        FadeTransition brandFade = new FadeTransition(Duration.millis(400), brandContainer);
        brandFade.setFromValue(0);
        brandFade.setToValue(1);

        // Loading indicator fade in
        FadeTransition loadingFade = new FadeTransition(Duration.millis(300), loadingIndicator);
        loadingFade.setFromValue(0);
        loadingFade.setToValue(1);

        // Pause before transitioning
        PauseTransition pause = new PauseTransition(Duration.millis(1000));

        // Sequential animation
        SequentialTransition sequence = new SequentialTransition(
                logoFade,
                brandFade,
                loadingFade,
                pause);

        // Play logo scale simultaneously with fade
        logoScale.play();

        sequence.setOnFinished(event -> {
            System.out.println("Animation finished, loading login screen");
            loadLoginScreen();
        });
        sequence.play();
    }

    private void loadLoginScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1400, 800);
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            // Simply switch to the new scene
            stage.close();
            stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("SafeNest - Login");
            stage.setMinWidth(1200);
            stage.setMinHeight(700);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error loading login screen: " + e.getMessage());
        }
    }
}
