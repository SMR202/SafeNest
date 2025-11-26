package com.example.controller;

import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.UserDAO;
import com.safenest.model.User;
import com.safenest.util.PasswordHasher;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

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

    private User currentUser;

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

        // Load user data from database
        loadUserSettings();

        // Add toggle listeners
        setupToggleListeners();

        // Initialize the simulation flag based on current toggle states
        updateAlertsSimulationFlag(ApplicationContext.getInstance());
    }

    private void loadUserSettings() {
        Task<User> task = new Task<>() {
            @Override
            protected User call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    User user = context.getCurrentUser();

                    if (user != null) {
                        // Refresh user data from database
                        UserDAO userDAO = context.getUserDAO();
                        return userDAO.findById(user.getUserId());
                    }
                    return null;

                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }
        };

        task.setOnSucceeded(e -> {
            currentUser = task.getValue();
            if (currentUser != null) {
                // Populate UI fields
                Platform.runLater(() -> {
                    if (fullNameField != null)
                        fullNameField.setText(currentUser.getName());
                    if (emailField != null)
                        emailField.setText(currentUser.getEmail());
                    if (phoneField != null)
                        phoneField.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "");
                });
            }
        });

        task.setOnFailed(e -> {
            System.err.println("Failed to load user settings: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    /**
     * Updates the global flag that controls whether demo alerts should be generated.
     * If at least one of Motion/Door/Camera alerts is enabled, we turn it on.
     */
    private void updateAlertsSimulationFlag(ApplicationContext context) {
        boolean enabled =
                (motionAlertsToggle != null && motionAlertsToggle.isSelected()) ||
                        (doorAlertsToggle != null && doorAlertsToggle.isSelected()) ||
                        (cameraAlertsToggle != null && cameraAlertsToggle.isSelected());

        context.setAlertsSimulationEnabled(enabled);
    }

    private void setupToggleListeners() {
        ApplicationContext context = ApplicationContext.getInstance();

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
                updateAlertsSimulationFlag(context);
            });
        }

        if (doorAlertsToggle != null) {
            doorAlertsToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Door/Window alerts: " + (newVal ? "enabled" : "disabled"));
                updateAlertsSimulationFlag(context);
            });
        }

        if (cameraAlertsToggle != null) {
            cameraAlertsToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
                System.out.println("Camera alerts: " + (newVal ? "enabled" : "disabled"));
                updateAlertsSimulationFlag(context);
            });
        }

        // (other toggles – autoArmToggle, etc – can stay as they are)
    }

    @FXML
    private void handleSaveAccount() {
        if (currentUser == null)
            return;

        String newName = fullNameField.getText().trim();
        String newEmail = emailField.getText().trim();
        String newPhone = phoneField.getText().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            showAlert("Please fill in all required fields");
            return;
        }

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    UserDAO userDAO = context.getUserDAO();

                    // Update user object
                    currentUser.setName(newName);
                    currentUser.setEmail(newEmail);
                    currentUser.setPhone(newPhone.isEmpty() ? null : newPhone);

                    // Save to database
                    return userDAO.update(currentUser);

                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                showSuccess("Account settings saved successfully");
                // Update sidebar with new name
                if (sidebarController != null && currentUser != null) {
                    sidebarController.updateUserInfo(currentUser.getName(), currentUser.getRole().toString());
                }
            } else {
                showAlert("Failed to save account settings");
            }
        });

        task.setOnFailed(e -> {
            showAlert("Error saving settings: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    @FXML
    private void handleUpdatePassword() {
        if (currentUser == null)
            return;

        // Create password dialog
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Update Password");
        dialog.setHeaderText("Enter your current and new password");

        // Set button types
        ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);

        // Create fields
        PasswordField currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Current Password");

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm New Password");

        VBox content = new VBox(10);
        content.getChildren().addAll(
                new Label("Current Password:"), currentPasswordField,
                new Label("New Password:"), newPasswordField,
                new Label("Confirm Password:"), confirmPasswordField);

        dialog.getDialogPane().setContent(content);

        // Convert result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == updateButtonType) {
                return new String[] {
                        currentPasswordField.getText(),
                        newPasswordField.getText(),
                        confirmPasswordField.getText()
                };
            }
            return null;
        });

        dialog.showAndWait().ifPresent(passwords -> {
            String currentPass = passwords[0];
            String newPass = passwords[1];
            String confirmPass = passwords[2];

            if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                showAlert("All fields are required");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                showAlert("New passwords do not match");
                return;
            }

            if (newPass.length() < 6) {
                showAlert("Password must be at least 6 characters");
                return;
            }

            // Verify current password and update
            updatePasswordInDatabase(currentPass, newPass);
        });
    }

    private void updatePasswordInDatabase(String currentPassword, String newPassword) {
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    // Verify current password
                    if (!currentUser.validateCredentials(currentPassword)) {
                        Platform.runLater(() -> showAlert("Current password is incorrect"));
                        return false;
                    }

                    ApplicationContext context = ApplicationContext.getInstance();
                    UserDAO userDAO = context.getUserDAO();

                    // Hash new password
                    String newHash = PasswordHasher.hashPassword(newPassword);
                    currentUser.setPasswordHash(newHash);

                    // Update in database
                    return userDAO.update(currentUser);

                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                showSuccess("Password updated successfully");
            } else {
                showAlert("Failed to update password");
            }
        });

        task.setOnFailed(e -> {
            showAlert("Error updating password: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    @FXML
    private void handleEnable2FA() {
        showAlert("Two-factor authentication feature coming soon");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Settings");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
