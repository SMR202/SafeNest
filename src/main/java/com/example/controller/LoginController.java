package com.example.controller;

import com.example.util.ApplicationContext;
import com.safenest.model.Home;
import com.safenest.model.User;
import com.safenest.service.AuthenticationService;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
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
import com.safenest.model.enums.UserRole;
import java.util.Optional;

import java.io.IOException;
import java.util.List;
import java.util.prefs.Preferences;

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
    private de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView passwordIcon;

    // Preferences for Remember Me
    private static final String PREFS_EMAIL_KEY = "saved_email";
    private static final String PREFS_REMEMBER_KEY = "remember_me";
    private final Preferences prefs = Preferences.userNodeForPackage(LoginController.class);

    @FXML
    public void initialize() {
        // Load saved credentials if Remember Me was checked
        boolean rememberMe = prefs.getBoolean(PREFS_REMEMBER_KEY, false);
        if (rememberMe) {
            String savedEmail = prefs.get(PREFS_EMAIL_KEY, "");
            if (!savedEmail.isEmpty()) {
                emailField.setText(savedEmail);
                rememberMeCheckbox.setSelected(true);
            }
        } else {
            // Set default email from the design
            emailField.setText("sameeramjad202@gmail.com");
        }

        // Get the icon from the button
        if (togglePasswordBtn != null && togglePasswordBtn.getGraphic() instanceof FontAwesomeIconView) {
            passwordIcon = (FontAwesomeIconView) togglePasswordBtn.getGraphic();
        }

        // Add enter key support
        emailField.setOnKeyPressed(this::handleEnterKey);
        passwordField.setOnKeyPressed(this::handleEnterKey);
    }

    @FXML
    private void handleSignIn() {
        String email = emailField.getText().trim();
        String password = isPasswordVisible ? visiblePasswordField.getText() : passwordField.getText();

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

        // Disable sign-in button during authentication
        Button signInBtn = (Button) emailField.getScene().lookup(".primary-button");
        if (signInBtn != null) {
            signInBtn.setDisable(true);
        }

        // Background task to authenticate with password
        Task<User> authTask = new Task<>() {
            @Override
            protected User call() {
                ApplicationContext ctx = ApplicationContext.getInstance();
                AuthenticationService authService = ctx.getAuthenticationService();
                // Authenticate using email as loginId
                return authService.authenticate(email, password);
            }

            @Override
            protected void succeeded() {
                if (signInBtn != null) {
                    signInBtn.setDisable(false);
                }

                User user = getValue();
                if (user == null) {
                    // Authentication failed
                    showAlert("Login Failed", "Invalid email or password. Please try again.");
                    return;
                }

                // ====== STEP 2: Generate and send OTP ======
                ApplicationContext ctx = ApplicationContext.getInstance();
                AuthenticationService authService = ctx.getAuthenticationService();

                String otp = authService.generateOtpForUser(user);
                if (otp == null) {
                    showAlert("Error", "Failed to generate OTP. Please try again.");
                    return;
                }

                // For now, we just "send" via console + info dialog
                // (later this can go through SMS or email)
                showInfo(
                        "OTP Sent",
                        "A one-time code has been sent to your registered contact.\n\n" +
                                "For testing, your OTP is: " + otp);

                // Prompt user for OTP
                TextInputDialog otpDialog = new TextInputDialog();
                otpDialog.setTitle("Two-Factor Authentication");
                otpDialog.setHeaderText("Enter the 6-digit OTP to complete sign-in");
                otpDialog.setContentText("OTP:");

                Optional<String> otpResult = otpDialog.showAndWait();
                if (!otpResult.isPresent()) {
                    showAlert("Login Cancelled", "You cancelled the OTP verification.");
                    return;
                }

                String inputOtp = otpResult.get().trim();
                boolean otpValid = authService.verifyOtp(user.getUserId(), inputOtp);
                if (!otpValid) {
                    showAlert("Invalid OTP", "The OTP you entered is incorrect. Please try signing in again.");
                    return;
                }

                // ====== STEP 3: Finalize login (Remember Me, session, homes, navigation)
                // ======

                // Handle Remember Me
                if (rememberMeCheckbox.isSelected()) {
                    prefs.put(PREFS_EMAIL_KEY, email);
                    prefs.putBoolean(PREFS_REMEMBER_KEY, true);
                } else {
                    prefs.remove(PREFS_EMAIL_KEY);
                    prefs.putBoolean(PREFS_REMEMBER_KEY, false);
                }

                // Store user in ApplicationContext & create session
                ctx.setCurrentUser(user, "127.0.0.1");

                // Load user's first home
                try {
                    List<Home> homes = ctx.getHomeDAO().findByUserId(user.getUserId());
                    if (!homes.isEmpty()) {
                        ctx.setCurrentHome(homes.get(0));
                        System.out.println("✅ Loaded home: " + homes.get(0).getAddress());
                    }
                } catch (Exception e) {
                    System.err.println("⚠️ Could not load home: " + e.getMessage());
                }

                // Navigate based on role
                try {
                    navigateToHome(user);
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Error", "Failed to load home screen: " + e.getMessage());
                }
            }

            @Override
            protected void failed() {
                if (signInBtn != null) {
                    signInBtn.setDisable(false);
                }
                Throwable exception = getException();
                if (exception != null) {
                    exception.printStackTrace();
                    showAlert("Error", "Authentication error: " + exception.getMessage());
                } else {
                    showAlert("Error", "Unknown authentication error.");
                }
            }
        };

        // Run authentication task
        new Thread(authTask, "auth-task").start();
    }

    private void navigateToHome(User user) throws IOException {
        String fxmlPath;
        String title;

        if (user != null && user.getRole() == UserRole.ADMIN) {
            fxmlPath = "/com/example/admin_users.fxml";
            title = "SafeNest - User Management";
        } else {
            fxmlPath = "/com/example/dashboard.fxml";
            title = "SafeNest - Dashboard";
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1400, 900);
        scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle(title);
        stage.setMinWidth(1200);
        stage.setMinHeight(700);
    }

    private void navigateToAdminUsers() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/admin_users.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1400, 900);
        scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
        stage.setTitle("SafeNest - User Management");
        stage.setMinWidth(1200);
        stage.setMinHeight(700);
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
        if (passwordField.getParent() instanceof HBox) {
            HBox container = (HBox) passwordField.getParent();

            if (!isPasswordVisible) {
                // Show password: Replace PasswordField with TextField
                if (visiblePasswordField == null) {
                    visiblePasswordField = new TextField();
                    visiblePasswordField.getStyleClass().add("custom-textfield");
                    HBox.setHgrow(visiblePasswordField, javafx.scene.layout.Priority.ALWAYS);
                }

                visiblePasswordField.setText(passwordField.getText());
                int index = container.getChildren().indexOf(passwordField);
                container.getChildren().set(index, visiblePasswordField);
                visiblePasswordField.requestFocus();
                visiblePasswordField.positionCaret(visiblePasswordField.getText().length());

                // Change icon to EYE_SLASH
                if (passwordIcon != null) {
                    passwordIcon.setGlyphName("EYE_SLASH");
                }

                isPasswordVisible = true;
            } else {
                // Hide password: Replace TextField with PasswordField
                passwordField.setText(visiblePasswordField.getText());
                int index = container.getChildren().indexOf(visiblePasswordField);
                container.getChildren().set(index, passwordField);
                passwordField.requestFocus();
                passwordField.positionCaret(passwordField.getText().length());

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
