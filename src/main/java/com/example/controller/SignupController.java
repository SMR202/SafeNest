package com.example.controller;

import com.example.util.ApplicationContext;
import com.safenest.dao.HomeDAO;
import com.safenest.dao.UserDAO;
import com.safenest.model.Home;
import com.safenest.model.User;
import com.safenest.model.enums.UserRole;
import com.safenest.util.PasswordHasher;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Timestamp;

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

    private TextField visiblePasswordField;
    private TextField visibleConfirmPasswordField;
    private boolean isPasswordVisible = false;
    private de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView passwordIcon;

    @FXML
    public void initialize() {
        // Get the icon from the button
        if (togglePasswordBtn != null && togglePasswordBtn.getGraphic() instanceof FontAwesomeIconView) {
            passwordIcon = (FontAwesomeIconView) togglePasswordBtn.getGraphic();
        }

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
        String password = isPasswordVisible ? visiblePasswordField.getText() : passwordField.getText();
        String confirmPassword = isPasswordVisible ? visibleConfirmPasswordField.getText()
                : confirmPasswordField.getText();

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

        if (password.length() < 6) {
            showAlert("Validation Error", "Password must be at least 6 characters long.");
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

        // Create account in database
        Task<Boolean> signupTask = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    UserDAO userDAO = context.getUserDAO();
                    HomeDAO homeDAO = context.getHomeDAO();

                    // Check if email already exists
                    User existingUser = userDAO.findByEmail(email);
                    if (existingUser != null) {
                        Platform.runLater(
                                () -> showAlert("Registration Error", "An account with this email already exists."));
                        return false;
                    }

                    // Hash password
                    String hashedPassword = PasswordHasher.hashPassword(password);

                    // Create user
                    User newUser = new User();
                    newUser.setName(fullName);
                    newUser.setEmail(email);
                    newUser.setLoginId(email); // Use email as login_id
                    newUser.setPasswordHash(hashedPassword);
                    newUser.setPin("0000"); // Default PIN, user can change later
                    newUser.setRole(UserRole.USER); // Default role
                    newUser.setStatus(com.safenest.model.enums.AccountStatus.ACTIVE); // Set active status
                    newUser.setCreatedAt(new Timestamp(System.currentTimeMillis()));

                    User createdUser = userDAO.create(newUser);

                    if (createdUser == null) {
                        Platform.runLater(() -> showAlert("Registration Error", "Failed to create user account."));
                        return false;
                    }

                    // Create default home for user
                    Home newHome = new Home();
                    newHome.setUserId(createdUser.getUserId());
                    newHome.setAddress("Home Address (Please update in settings)");
                    newHome.setSystemMode(com.safenest.model.enums.SystemMode.DISARMED);
                    newHome.setCreatedAt(new Timestamp(System.currentTimeMillis()));

                    Home createdHome = homeDAO.create(newHome);

                    if (createdHome == null) {
                        Platform.runLater(() -> showAlert("Registration Error", "Failed to create home."));
                        return false;
                    }

                    System.out.println("Account created successfully for: " + fullName + " (" + email + ")");
                    return true;

                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> showAlert("Registration Error",
                            "An error occurred during registration: " + e.getMessage()));
                    return false;
                }
            }
        };

        signupTask.setOnSucceeded(e -> {
            if (signupTask.getValue()) {
                showInfo("Account Created",
                        "Welcome to SafeNest! Your account has been created successfully. Please login with your credentials.");

                // Navigate to login page
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/login.fxml"));
                    Parent root = loader.load();

                    Scene scene = new Scene(root, 1400, 800);
                    scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

                    Stage stage = (Stage) fullNameField.getScene().getWindow();
                    stage.setScene(scene);
                    stage.setTitle("SafeNest - Login");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    showAlert("Error", "Failed to load login page.");
                }
            }
        });

        new Thread(signupTask).start();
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
        if (passwordField.getParent() instanceof HBox) {
            HBox passwordContainer = (HBox) passwordField.getParent();
            HBox confirmContainer = (HBox) confirmPasswordField.getParent();

            if (!isPasswordVisible) {
                // Show passwords: Replace PasswordFields with TextFields
                if (visiblePasswordField == null) {
                    visiblePasswordField = new TextField();
                    visiblePasswordField.getStyleClass().add("custom-textfield");
                    visiblePasswordField.setPromptText("Create a strong password");
                    HBox.setHgrow(visiblePasswordField, javafx.scene.layout.Priority.ALWAYS);
                }

                if (visibleConfirmPasswordField == null) {
                    visibleConfirmPasswordField = new TextField();
                    visibleConfirmPasswordField.getStyleClass().add("custom-textfield");
                    visibleConfirmPasswordField.setPromptText("Confirm your password");
                    HBox.setHgrow(visibleConfirmPasswordField, javafx.scene.layout.Priority.ALWAYS);
                }

                visiblePasswordField.setText(passwordField.getText());
                visibleConfirmPasswordField.setText(confirmPasswordField.getText());

                int passwordIndex = passwordContainer.getChildren().indexOf(passwordField);
                int confirmIndex = confirmContainer.getChildren().indexOf(confirmPasswordField);

                passwordContainer.getChildren().set(passwordIndex, visiblePasswordField);
                confirmContainer.getChildren().set(confirmIndex, visibleConfirmPasswordField);

                // Change icon to EYE_SLASH
                if (passwordIcon != null) {
                    passwordIcon.setGlyphName("EYE_SLASH");
                }

                isPasswordVisible = true;
            } else {
                // Hide passwords: Replace TextFields with PasswordFields
                passwordField.setText(visiblePasswordField.getText());
                confirmPasswordField.setText(visibleConfirmPasswordField.getText());

                int passwordIndex = passwordContainer.getChildren().indexOf(visiblePasswordField);
                int confirmIndex = confirmContainer.getChildren().indexOf(visibleConfirmPasswordField);

                passwordContainer.getChildren().set(passwordIndex, passwordField);
                confirmContainer.getChildren().set(confirmIndex, confirmPasswordField);

                // Change icon back to EYE
                if (passwordIcon != null) {
                    passwordIcon.setGlyphName("EYE");
                }

                isPasswordVisible = false;
            }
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
