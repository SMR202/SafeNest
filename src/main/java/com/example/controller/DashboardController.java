package com.example.controller;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {

    // User Profile
    @FXML
    private Button userProfileBtn;
    @FXML
    private Label userNameLabel;
    @FXML
    private Label userRoleLabel;

    // Security Status
    @FXML
    private HBox securityStatusBox;
    @FXML
    private Label securityModeLabel;

    // Navigation Buttons
    @FXML
    private Button dashboardBtn;
    @FXML
    private Button devicesBtn;
    @FXML
    private Button alertsBtn;
    @FXML
    private Button schedulesBtn;
    @FXML
    private Button historyBtn;
    @FXML
    private Button addDeviceBtn;
    @FXML
    private Button settingsBtn;
    @FXML
    private Button logoutBtn;

    // Security Mode Buttons
    @FXML
    private Button modeDisarmedBtn;
    @FXML
    private Button modeArmedHomeBtn;
    @FXML
    private Button modeArmedAwayBtn;

    // Check icons for mode buttons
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

    private String currentSecurityMode = "disarmed";
    private List<Alert> alerts = new ArrayList<>();

    @FXML
    public void initialize() {
        System.out.println("Dashboard initialized");

        // Initialize alerts data
        initializeAlerts();

        // Populate alerts
        populateAlerts();

        // Set initial security mode
        updateSecurityMode("disarmed");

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

    // Navigation Handlers
    @FXML
    private void handleDashboard() {
        setActiveNavButton(dashboardBtn);
        System.out.println("Navigate to Dashboard");
    }

    @FXML
    private void handleDevices() {
        setActiveNavButton(devicesBtn);
        System.out.println("Navigate to Devices");
        navigateTo("/com/example/devices.fxml", "SafeNest - Devices");
    }

    @FXML
    private void handleAlerts() {
        setActiveNavButton(alertsBtn);
        System.out.println("Navigate to Alerts");
    }

    @FXML
    private void handleSchedules() {
        setActiveNavButton(schedulesBtn);
        System.out.println("Navigate to Schedules");
    }

    @FXML
    private void handleHistory() {
        setActiveNavButton(historyBtn);
        System.out.println("Navigate to History");
    }

    @FXML
    private void handleAddDevice() {
        System.out.println("Navigate to Add Device");
    }

    @FXML
    private void handleSettings() {
        setActiveNavButton(settingsBtn);
        System.out.println("Navigate to Settings");
    }

    @FXML
    private void handleLogout() {
        System.out.println("Logout clicked");
        // TODO: Navigate back to login
    }

    @FXML
    private void handleProfileClick() {
        System.out.println("Profile clicked");
    }

    @FXML
    private void handleViewAllAlerts() {
        handleAlerts();
    }

    // Security Mode Handlers
    @FXML
    private void handleModeDisarmed() {
        updateSecurityMode("disarmed");
    }

    @FXML
    private void handleModeArmedHome() {
        updateSecurityMode("armed-home");
    }

    @FXML
    private void handleModeArmedAway() {
        updateSecurityMode("armed-away");
    }

    private void updateSecurityMode(String mode) {
        currentSecurityMode = mode;

        // Remove active class from all mode buttons
        modeDisarmedBtn.getStyleClass().remove("mode-btn-active");
        modeArmedHomeBtn.getStyleClass().remove("mode-btn-active");
        modeArmedAwayBtn.getStyleClass().remove("mode-btn-active");

        // Remove active class from all mode buttons and hide check icons
        modeDisarmedBtn.getStyleClass().removeAll("mode-btn-active-green", "mode-btn-active-amber",
                "mode-btn-active-red");
        modeArmedHomeBtn.getStyleClass().removeAll("mode-btn-active-green", "mode-btn-active-amber",
                "mode-btn-active-red");
        modeArmedAwayBtn.getStyleClass().removeAll("mode-btn-active-green", "mode-btn-active-amber",
                "mode-btn-active-red");

        // Hide all check icons
        if (modeArmedHomeCheck != null)
            modeArmedHomeCheck.setVisible(false);
        if (modeArmedAwayCheck != null)
            modeArmedAwayCheck.setVisible(false);

        // Update security status box
        securityStatusBox.getStyleClass().removeAll("status-disarmed", "status-armed-home", "status-armed-away");

        // Add active class to selected mode and show check icon
        switch (mode) {
            case "disarmed":
                modeDisarmedBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-green");
                securityModeLabel.setText("Disarmed");
                securityStatusBox.getStyleClass().add("status-disarmed");
                break;
            case "armed-home":
                modeArmedHomeBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-amber");
                if (modeArmedHomeCheck != null)
                    modeArmedHomeCheck.setVisible(true);
                securityModeLabel.setText("Armed Home");
                securityStatusBox.getStyleClass().add("status-armed-home");
                break;
            case "armed-away":
                modeArmedAwayBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-red");
                if (modeArmedAwayCheck != null)
                    modeArmedAwayCheck.setVisible(true);
                securityModeLabel.setText("Armed Away");
                securityStatusBox.getStyleClass().add("status-armed-away");
                break;
        }

        System.out.println("Security mode changed to: " + mode);
    }

    private void setActiveNavButton(Button activeButton) {
        // Remove active class from all navigation buttons
        dashboardBtn.getStyleClass().remove("nav-btn-active");
        devicesBtn.getStyleClass().remove("nav-btn-active");
        alertsBtn.getStyleClass().remove("nav-btn-active");
        schedulesBtn.getStyleClass().remove("nav-btn-active");
        historyBtn.getStyleClass().remove("nav-btn-active");
        settingsBtn.getStyleClass().remove("nav-btn-active");

        // Add active class to the selected button
        if (activeButton != null && !activeButton.getStyleClass().contains("nav-btn-active")) {
            activeButton.getStyleClass().add("nav-btn-active");
        }
    }

    private void navigateTo(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1400, 800);
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            e.printStackTrace();
        }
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
