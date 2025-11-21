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

public class SignupController {

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private CheckBox termsCheckbox;

    @FXML
    private Button togglePasswordBtn;

    private boolean isPasswordVisible = false;

    @FXML
    public void initialize() {
        // Add enter key support
        fullNameField.setOnKeyPressed(this::handleEnterKey);
        emailField.setOnKeyPressed(this::handleEnterKey);
        phoneField.setOnKeyPressed(this::handleEnterKey);
        passwordField.setOnKeyPressed(this::handleEnterKey);
        confirmPasswordField.setOnKeyPressed(this::handleEnterKey);
    }

    @FXML
    private void handleSignUp() {
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validation
        if (fullName.isEmpty()) {
            showAlert("Validation Error", "Please enter your full name.");
            return;
        }

        if (email.isEmpty()) {
            showAlert("Validation Error", "Please enter your email address.");
            return;
        }

        if (!isValidEmail(email)) {
            showAlert("Validation Error", "Please enter a valid email address.");
            return;
        }

        if (password.isEmpty()) {
            showAlert("Validation Error", "Please enter a password.");
            return;
        }

        if (password.length() < 8) {
            showAlert("Validation Error", "Password must be at least 8 characters long.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Validation Error", "Passwords do not match.");
            return;
        }

        if (!termsCheckbox.isSelected()) {
            showAlert("Validation Error", "You must agree to the Terms & Conditions.");
            return;
        }

        // TODO: Implement actual registration logic
        System.out.println("Creating account for: " + fullName + " (" + email + ")");
        if (!phone.isEmpty()) {
            System.out.println("Phone: " + phone);
        }

        // Show success message
        showInfo("Account Created", "Welcome to SecureHome! Your account has been created successfully.");

        // TODO: Navigate to login or dashboard
    }

    @FXML
    private void handleSignIn() {
        try {
            // Load login page
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1400, 800);
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            Stage stage = (Stage) fullNameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("SecureHome - Login");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load login page.");
        }
    }

    @FXML
    private void handleTermsClick() {
        showInfo("Terms & Conditions", "Terms & Conditions will be displayed here.");
    }

    @FXML
    private void togglePasswordVisibility() {
        // This is a simplified version - in production you'd swap between
        // PasswordField and TextField
        isPasswordVisible = !isPasswordVisible;

        if (isPasswordVisible) {
            showInfo("Toggle Password", "Password visibility toggled (full implementation requires UI swap).");
        }
    }

    private void handleEnterKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleSignUp();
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
