package com.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private CheckBox rememberMeCheckbox;

    @FXML
    private Button togglePasswordBtn;

    private TextField visiblePasswordField;
    private boolean isPasswordVisible = false;

    @FXML
    public void initialize() {
        // Set default email from the design
        emailField.setText("sameeramjad202@gmail.com");

        // Add enter key support
        emailField.setOnKeyPressed(this::handleEnterKey);
        passwordField.setOnKeyPressed(this::handleEnterKey);
    }

    @FXML
    private void handleSignIn() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty()) {
            showAlert("Validation Error", "Please enter your email address.");
            return;
        }

        if (password.isEmpty()) {
            showAlert("Validation Error", "Please enter your password.");
            return;
        }

        if (!isValidEmail(email)) {
            showAlert("Validation Error", "Please enter a valid email address.");
            return;
        }

        // TODO: Implement actual authentication logic
        System.out.println("Signing in with email: " + email);
        System.out.println("Remember me: " + rememberMeCheckbox.isSelected());

        // Navigate to dashboard
        try {
            navigateToDashboard();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load dashboard: " + e.getMessage());
        }
    }

    private void navigateToDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/dashboard.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1400, 900);
        scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("SafeNest - Dashboard");
        stage.setMinWidth(1200);
        stage.setMinHeight(700);
    }

    @FXML
    private void handleSignUp() {
        try {
            // Load signup page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/signup.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1400, 800);
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("SecureHome - Sign Up");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load signup page.");
        }
    }

    @FXML
    private void handleForgotPassword() {
        System.out.println("Forgot password clicked");
        // TODO: Navigate to password recovery
        showInfo("Password Recovery", "Password recovery feature coming soon.");
    }

    @FXML
    private void togglePasswordVisibility() {
        // This is a simplified version - in production you'd swap between
        // PasswordField and TextField
        isPasswordVisible = !isPasswordVisible;

        if (isPasswordVisible) {
            togglePasswordBtn.setText("🙈");
            showInfo("Toggle Password", "Password visibility toggled (full implementation requires UI swap).");
        } else {
            togglePasswordBtn.setText("👁");
        }
    }

    private void handleEnterKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleSignIn();
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
