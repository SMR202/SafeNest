package com.example.controller;

import com.example.util.SecurityModeManager;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

public class DashboardController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    // Security Mode Buttons
    @FXML
    private Button modeDisarmedBtn;
    @FXML
    private Button modeArmedHomeBtn;
    @FXML
    private Button modeArmedAwayBtn;

    // Check icons for mode buttons
    @FXML
    private FontAwesomeIconView modeDisarmedCheck;
    @FXML
    private FontAwesomeIconView modeArmedHomeCheck;
    @FXML
    private FontAwesomeIconView modeArmedAwayCheck;

    // Camera StackPanes
    @FXML
    private StackPane camera1;
    @FXML
    private StackPane camera2;
    @FXML
    private StackPane camera3;
    @FXML
    private StackPane camera4;

    // Alerts Container
    @FXML
    private VBox alertsContainer;

    private List<Alert> alerts = new ArrayList<>();

    @FXML
    public void initialize() {
        System.out.println("Dashboard initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("dashboard");
            // Load current security mode from manager
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
            updateSecurityMode(currentMode);
        }

        // Initialize alerts data
        initializeAlerts();

        // Populate alerts
        populateAlerts();

        // Load camera images
        loadCameraImages();
    }

    private void loadCameraImages() {
        String[] cameraUrls = {
                "https://images.unsplash.com/photo-1710679991900-6a7f96a77f1f?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxmcm9udCUyMGRvb3IlMjBlbnRyYW5jZXxlbnwxfHx8fDE3NjM3MDAyMDR8MA&ixlib=rb-4.1.0&q=80&w=1080",
                "https://images.unsplash.com/photo-1564200905357-42f4afd07b4d?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxiYWNreWFyZCUyMGdhcmRlbiUyMHZpZXd8ZW58MXx8fHwxNzYzNzAwMjA0fDA&ixlib=rb-4.1.0&q=80&w=1080",
                "https://images.unsplash.com/photo-1724582586529-62622e50c0b3?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxsaXZpbmclMjByb29tJTIwaW50ZXJpb3J8ZW58MXx8fHwxNzYzNzAwMjA1fDA&ixlib=rb-4.1.0&q=80&w=1080",
                "https://images.unsplash.com/photo-1762529484700-1a7aa5992aff?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=M3w3Nzg4Nzd8MHwxfHNlYXJjaHwxfHxob21lJTIwc2VjdXJpdHklMjBjYW1lcmElMjB2aWV3fGVufDF8fHx8MTc2MzcwMDIwNHww&ixlib=rb-4.1.0&q=80&w=1080"
        };

        StackPane[] cameras = { camera1, camera2, camera3, camera4 };

        for (int i = 0; i < cameras.length; i++) {
            if (cameras[i] != null) {
                try {
                    Image image = new Image(cameraUrls[i], true); // true for background loading
                    ImageView imageView = new ImageView(image);
                    imageView.setPreserveRatio(true);
                    imageView.fitWidthProperty().bind(cameras[i].widthProperty());
                    imageView.fitHeightProperty().bind(cameras[i].heightProperty());

                    // Add image as background layer
                    cameras[i].getChildren().add(0, imageView);
                } catch (Exception e) {
                    System.err.println("Error loading camera image " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
    }

    private void initializeAlerts() {
        alerts.add(new Alert("Motion detected in front yard area", "Front Yard", "medium", "5 minutes ago"));
        alerts.add(new Alert("Back door opened", "Back Door", "low", "15 minutes ago"));
        alerts.add(new Alert("Recording started", "Driveway", "low", "30 minutes ago"));
        alerts.add(new Alert("Window sensor triggered", "Living Room", "medium", "1 hour ago"));
        alerts.add(new Alert("Motion detected at entrance", "Front Door", "high", "2 hours ago"));
    }

    private void populateAlerts() {
        alertsContainer.getChildren().clear();

        for (int i = 0; i < Math.min(5, alerts.size()); i++) {
            Alert alert = alerts.get(i);
            alertsContainer.getChildren().add(createAlertItem(alert));
        }
    }

    private HBox createAlertItem(Alert alert) {
        HBox alertBox = new HBox();
        alertBox.setSpacing(12);
        alertBox.getStyleClass().add("alert-item");
        alertBox.setPadding(new Insets(12));

        // Alert Icon
        StackPane iconContainer = new StackPane();
        iconContainer.getStyleClass().addAll("alert-icon-box", "alert-icon-" + alert.severity);
        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName("WARNING");
        icon.setSize("16");
        icon.getStyleClass().add("alert-icon-fa");
        iconContainer.getChildren().add(icon);

        // Alert Content
        VBox contentBox = new VBox();
        contentBox.setSpacing(4);
        HBox.setHgrow(contentBox, javafx.scene.layout.Priority.ALWAYS);

        HBox topRow = new HBox();
        topRow.setSpacing(8);
        topRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label messageLabel = new Label(alert.message);
        messageLabel.getStyleClass().add("alert-message");
        HBox.setHgrow(messageLabel, javafx.scene.layout.Priority.ALWAYS);

        Label severityBadge = new Label(alert.severity);
        severityBadge.getStyleClass().addAll("alert-severity-badge", "badge-" + alert.severity);

        topRow.getChildren().addAll(messageLabel, severityBadge);

        Label detailsLabel = new Label(alert.location + " • " + alert.timestamp);
        detailsLabel.getStyleClass().add("alert-details");

        contentBox.getChildren().addAll(topRow, detailsLabel);

        alertBox.getChildren().addAll(iconContainer, contentBox);

        return alertBox;
    }

    // Security Mode Handlers
    @FXML
    private void handleModeDisarmed() {
        String mode = "disarmed";
        updateSecurityMode(mode);
        if (sidebarController != null) {
            sidebarController.setSecurityMode(mode);
        }
        SecurityModeManager.getInstance().setCurrentMode(mode);
    }

    @FXML
    private void handleModeArmedHome() {
        String mode = "home";
        updateSecurityMode(mode);
        if (sidebarController != null) {
            sidebarController.setSecurityMode(mode);
        }
        SecurityModeManager.getInstance().setCurrentMode(mode);
    }

    @FXML
    private void handleModeArmedAway() {
        String mode = "away";
        updateSecurityMode(mode);
        if (sidebarController != null) {
            sidebarController.setSecurityMode(mode);
        }
        SecurityModeManager.getInstance().setCurrentMode(mode);
    }

    private void updateSecurityMode(String mode) {
        // Remove active class from all mode buttons
        modeDisarmedBtn.getStyleClass().removeAll("mode-btn-active", "mode-btn-active-green");
        modeArmedHomeBtn.getStyleClass().removeAll("mode-btn-active", "mode-btn-active-amber");
        modeArmedAwayBtn.getStyleClass().removeAll("mode-btn-active", "mode-btn-active-red");

        // Hide all check icons
        modeDisarmedCheck.setVisible(false);
        modeArmedHomeCheck.setVisible(false);
        modeArmedAwayCheck.setVisible(false);

        // Update based on mode
        switch (mode) {
            case "disarmed":
                modeDisarmedBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-green");
                modeDisarmedCheck.setVisible(true);
                break;
            case "home":
                modeArmedHomeBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-amber");
                modeArmedHomeCheck.setVisible(true);
                break;
            case "away":
                modeArmedAwayBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-red");
                modeArmedAwayCheck.setVisible(true);
                break;
        }

        System.out.println("Security mode updated to: " + mode);
    }

    // View All Alerts Handler
    @FXML
    private void handleViewAllAlerts() {
        System.out.println("View all alerts");
    }

    // Alert data class
    private static class Alert {
        String message;
        String location;
        String severity;
        String timestamp;

        Alert(String message, String location, String severity, String timestamp) {
            this.message = message;
            this.location = location;
            this.severity = severity;
            this.timestamp = timestamp;
        }
    }
}
