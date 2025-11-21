package com.example.controller;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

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

        // Update security status box
        securityStatusBox.getStyleClass().removeAll("status-disarmed", "status-armed-home", "status-armed-away");

        // Add active class to selected mode
        switch (mode) {
            case "disarmed":
                modeDisarmedBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-green");
                securityModeLabel.setText("Disarmed");
                securityStatusBox.getStyleClass().add("status-disarmed");
                break;
            case "armed-home":
                modeArmedHomeBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-amber");
                securityModeLabel.setText("Armed Home");
                securityStatusBox.getStyleClass().add("status-armed-home");
                break;
            case "armed-away":
                modeArmedAwayBtn.getStyleClass().addAll("mode-btn-active", "mode-btn-active-red");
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
