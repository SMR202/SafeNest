package com.example.controller;

import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import com.safenest.model.enums.UserRole;

public class SidebarController {

    // User Profile
    @FXML
    private Button userProfileBtn;
    @FXML
    private Label userNameLabel;
    @FXML
    private Label userRoleLabel;
    @FXML
    private Button usersBtn;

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
    private Button testDevicesBtn;
    @FXML
    private Button alertsBtn;
    @FXML
    private Button alertRulesBtn;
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

    private String currentPage = "dashboard";
    private String securityMode = "disarmed";

    @FXML
    public void initialize() {
        ApplicationContext ctx = ApplicationContext.getInstance();
        User currentUser = ctx.getCurrentUser();
        if (usersBtn != null) {
            boolean isAdmin = currentUser != null && currentUser.getRole() == UserRole.ADMIN;
            usersBtn.setVisible(isAdmin);
            usersBtn.setManaged(isAdmin); // removes it from layout when hidden
        }
        updateActiveNavButton();
        // Load current security mode from manager
        String currentMode = SecurityModeManager.getInstance().getCurrentMode();
        setSecurityMode(currentMode);

        // Load user info
        loadUserInfo();
    }

    private void loadUserInfo() {
        try {
            ApplicationContext context = ApplicationContext.getInstance();
            User user = context.getCurrentUser();
            if (user != null) {
                updateUserInfo(user.getName(), user.getRole().toString());
            }
        } catch (Exception e) {
            System.err.println("Failed to load user info: " + e.getMessage());
        }
    }

    public void updateUserInfo(String name, String role) {
        Platform.runLater(() -> {
            if (userNameLabel != null) {
                userNameLabel.setText(name);
            }
            if (userRoleLabel != null) {
                userRoleLabel.setText(role);
            }
        });
    }

    public void setActivePage(String page) {
        this.currentPage = page;
        updateActiveNavButton();
    }

    private void updateActiveNavButton() {
        // Remove active class from all nav buttons
        dashboardBtn.getStyleClass().remove("nav-btn-active");
        devicesBtn.getStyleClass().remove("nav-btn-active");
        testDevicesBtn.getStyleClass().remove("nav-btn-active");
        alertsBtn.getStyleClass().remove("nav-btn-active");
        alertRulesBtn.getStyleClass().remove("nav-btn-active");
        schedulesBtn.getStyleClass().remove("nav-btn-active");
        historyBtn.getStyleClass().remove("nav-btn-active");
        if (usersBtn != null) {
            usersBtn.getStyleClass().remove("nav-btn-active");
        }

        // Add active class to current page button
        switch (currentPage) {
            case "dashboard":
                dashboardBtn.getStyleClass().add("nav-btn-active");
                break;
            case "devices":
                devicesBtn.getStyleClass().add("nav-btn-active");
                break;
            case "testdevices":
                testDevicesBtn.getStyleClass().add("nav-btn-active");
                break;
            case "alerts":
                alertsBtn.getStyleClass().add("nav-btn-active");
                break;
            case "alertrules":
                alertRulesBtn.getStyleClass().add("nav-btn-active");
                break;
            case "schedules":
                schedulesBtn.getStyleClass().add("nav-btn-active");
                break;
            case "history":
                historyBtn.getStyleClass().add("nav-btn-active");
                break;
            case "users":
                if (usersBtn != null) {
                    usersBtn.getStyleClass().add("nav-btn-active");
                }
                break;
        }
    }

    public void setSecurityMode(String mode) {
        this.securityMode = mode;
        SecurityModeManager.getInstance().setCurrentMode(mode);
        updateSecurityStatus();
    }

    private void updateSecurityStatus() {
        // Remove all status classes
        securityStatusBox.getStyleClass().removeAll("status-disarmed", "status-armed-home", "status-armed-away");

        // Add current status class
        switch (securityMode) {
            case "home":
                securityStatusBox.getStyleClass().add("status-armed-home");
                securityModeLabel.setText("Armed (Home)");
                break;
            case "away":
                securityStatusBox.getStyleClass().add("status-armed-away");
                securityModeLabel.setText("Armed (Away)");
                break;
            case "disarmed":
            default:
                securityStatusBox.getStyleClass().add("status-disarmed");
                securityModeLabel.setText("Disarmed");
                break;
        }
    }

    @FXML
    private void handleProfileClick() {
        navigateToPage("dashboard", "profile.fxml");
    }

    @FXML
    private void handleDashboard() {
        navigateToPage("dashboard", "dashboard.fxml");
    }

    @FXML
    private void handleDevices() {
        navigateToPage("devices", "devices.fxml");
    }

    @FXML
    private void handleTestDevices() {
        navigateToPage("testdevices", "testdevices.fxml");
    }

    @FXML
    private void handleAlerts() {
        navigateToPage("alerts", "alerts.fxml");
    }

    @FXML
    private void handleAlertRules() {
        navigateToPage("alertrules", "alertrules.fxml");
    }

    @FXML
    private void handleSchedules() {
        navigateToPage("schedules", "schedules.fxml");
    }

    @FXML
    private void handleHistory() {
        navigateToPage("history", "history.fxml");
    }

    @FXML
    private void handleAddDevice() {
        navigateToPage("devices", "adddevice.fxml");
    }

    @FXML
    private void handleSettings() {
        navigateToPage("settings", "settings.fxml");
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            Scene scene = new Scene(root, 1400, 900);
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("SafeNest - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void navigateToPage(String pageName, String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/" + fxmlFile));
            Parent root = loader.load();

            Stage stage = (Stage) dashboardBtn.getScene().getWindow();
            Scene scene = new Scene(root, 1400, 900);
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("SafeNest - " + pageName.substring(0, 1).toUpperCase() + pageName.substring(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUsers() {
        navigateToPage("users", "admin_users.fxml");
    }
}
