package com.example.controller;

import com.example.util.SecurityModeManager;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

public class SettingsController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    // Account Settings
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField phoneField;
    @FXML
    private ComboBox<String> timezoneCombo;

    // Notification Toggles
    @FXML
    private ToggleButton pushToggle;
    @FXML
    private ToggleButton emailToggle;
    @FXML
    private ToggleButton smsToggle;
    @FXML
    private ToggleButton motionAlertsToggle;
    @FXML
    private ToggleButton doorAlertsToggle;
    @FXML
    private ToggleButton cameraAlertsToggle;

    // Security Toggles
    @FXML
    private ToggleButton autoArmToggle;

    // Preferences Toggles
    @FXML
    private ToggleButton darkModeToggle;
    @FXML
    private ToggleButton soundEffectsToggle;
    @FXML
    private ComboBox<String> languageCombo;

    @FXML
    public void initialize() {
        System.out.println("Settings initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("settings");
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Set default values
        if (timezoneCombo != null) {
            timezoneCombo.getItems().addAll(
                    "Eastern Time (ET)",
                    "Central Time (CT)",
                    "Mountain Time (MT)",
                    "Pacific Time (PT)");
            timezoneCombo.setValue("Eastern Time (ET)");
        }

        if (languageCombo != null) {
            languageCombo.getItems().addAll(
                    "English",
                    "Spanish",
                    "French",
                    "German");
            languageCombo.setValue("English");
        }

        // Add toggle listeners
        setupToggleListeners();
    }

    private void setupToggleListeners() {
        if (pushToggle != null) {
            pushToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Push notifications: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (emailToggle != null) {
            emailToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Email notifications: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (smsToggle != null) {
            smsToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("SMS alerts: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (motionAlertsToggle != null) {
            motionAlertsToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Motion alerts: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (doorAlertsToggle != null) {
            doorAlertsToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Door/Window alerts: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (cameraAlertsToggle != null) {
            cameraAlertsToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Camera alerts: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (autoArmToggle != null) {
            autoArmToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Auto-arm system: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (darkModeToggle != null) {
            darkModeToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Dark mode: " + (newVal ? "enabled" : "disabled"));
            });
        }

        if (soundEffectsToggle != null) {
            soundEffectsToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Sound effects: " + (newVal ? "enabled" : "disabled"));
            });
        }
    }

    @FXML
    private void handleSaveAccount() {
        System.out.println("Saving account settings:");
        System.out.println("  Name: " + fullNameField.getText());
        System.out.println("  Email: " + emailField.getText());
        System.out.println("  Phone: " + phoneField.getText());
        System.out.println("  Timezone: " + timezoneCombo.getValue());
    }

    @FXML
    private void handleUpdatePassword() {
        System.out.println("Update password clicked");
    }

    @FXML
    private void handleEnable2FA() {
        System.out.println("Enable 2FA clicked");
    }
}
