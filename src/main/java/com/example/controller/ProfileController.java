package com.example.controller;

import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.*;
import com.safenest.model.*;
import com.safenest.model.enums.AlertStatus;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ProfileController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    // Profile UI Elements
    @FXML
    private Label avatarLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Label emailLabel;

    @FXML
    private HBox phoneBox;

    @FXML
    private Label phoneLabel;

    @FXML
    private Label addressLabel;

    // Statistics UI Elements
    @FXML
    private Label devicesCountLabel;

    @FXML
    private Label daysActiveLabel;

    @FXML
    private Label alertsResolvedLabel;

    // Security Preferences UI Elements
    @FXML
    private Label defaultModeLabel;

    // Activity Container
    @FXML
    private VBox activityContainer;

    @FXML
    public void initialize() {
        System.out.println("Profile initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("dashboard"); // Profile doesn't have a nav item
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Load profile data from database
        loadProfileData();

        // Load recent activity from database
        loadRecentActivity();
    }

    private void loadProfileData() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    User currentUser = context.getCurrentUser();
                    Home currentHome = context.getCurrentHome();

                    if (currentUser == null) {
                        System.err.println("No current user found");
                        return null;
                    }

                    // Get DAOs
                    DeviceDAO deviceDAO = context.getDeviceDAO();
                    AlertDAO alertDAO = context.getAlertDAO();

                    // Calculate avatar initials
                    String name = currentUser.getName();
                    String initials = "";
                    if (name != null && !name.isEmpty()) {
                        String[] parts = name.trim().split("\\s+");
                        if (parts.length >= 2) {
                            initials = parts[0].substring(0, 1).toUpperCase() + parts[1].substring(0, 1).toUpperCase();
                        } else if (parts.length == 1) {
                            initials = parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
                        }
                    }

                    // Format role
                    String role = currentUser.getRole() != null ? currentUser.getRole().toString() : "USER";

                    // Get home address
                    String address = "No Address";
                    if (currentHome != null && currentHome.getAddress() != null) {
                        address = currentHome.getAddress();
                    }

                    // Get statistics
                    int deviceCount = 0;
                    if (currentHome != null) {
                        List<Device> devices = deviceDAO.findByHomeId(currentHome.getHomeId());
                        deviceCount = devices.size();
                    }

                    // Calculate days active
                    long daysActive = 0;
                    if (currentUser.getCreatedAt() != null) {
                        LocalDateTime createdTime = currentUser.getCreatedAt().toLocalDateTime();
                        LocalDateTime now = LocalDateTime.now();
                        daysActive = ChronoUnit.DAYS.between(createdTime, now);
                        if (daysActive < 1)
                            daysActive = 1; // Show at least 1 day
                    }

                    // Get resolved alerts count
                    List<com.safenest.model.Alert> allAlerts = alertDAO.findAll();
                    long resolvedCount = allAlerts.stream()
                            .filter(alert -> alert.getStatus() == AlertStatus.RESOLVED ||
                                    alert.getStatus() == AlertStatus.ACKNOWLEDGED)
                            .count(); // Update UI on JavaFX thread
                    String finalInitials = initials;
                    String finalRole = role;
                    String finalAddress = address;
                    int finalDeviceCount = deviceCount;
                    long finalDaysActive = daysActive;
                    long finalResolvedCount = resolvedCount;

                    Platform.runLater(() -> {
                        avatarLabel.setText(finalInitials);
                        nameLabel.setText(currentUser.getName());
                        roleLabel.setText(finalRole);
                        emailLabel.setText(currentUser.getEmail());

                        // Phone is not in database, so hide it
                        phoneBox.setVisible(false);
                        phoneBox.setManaged(false);

                        addressLabel.setText(finalAddress);

                        // Update statistics
                        devicesCountLabel.setText(String.valueOf(finalDeviceCount));
                        daysActiveLabel.setText(String.valueOf(finalDaysActive));
                        alertsResolvedLabel.setText(String.valueOf(finalResolvedCount));

                        // Update security preferences - show current system mode
                        if (currentHome != null && currentHome.getSystemMode() != null) {
                            String mode = currentHome.getSystemMode().toString();
                            // Format mode for display
                            String displayMode = mode;
                            switch (mode.toUpperCase()) {
                                case "HOME":
                                case "ARMED_HOME":
                                case "ARMED HOME":
                                    displayMode = "Armed Home";
                                    break;
                                case "AWAY":
                                case "ARMED_AWAY":
                                case "ARMED AWAY":
                                    displayMode = "Armed Away";
                                    break;
                                case "DISARMED":
                                    displayMode = "Disarmed";
                                    break;
                                default:
                                    displayMode = mode.replace("_", " ");
                            }
                            defaultModeLabel.setText(displayMode);
                        }

                        // Update sidebar
                        if (sidebarController != null) {
                            sidebarController.updateUserInfo(currentUser.getName(), finalRole);
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };

        new Thread(task).start();
    }

    private void loadRecentActivity() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    EventDAO eventDAO = context.getEventDAO();

                    // Get recent events
                    List<Event> events = eventDAO.findAll();

                    // Sort by timestamp descending and take top 5
                    events.sort((e1, e2) -> e2.getTimestamp().compareTo(e1.getTimestamp()));
                    int count = Math.min(5, events.size());

                    Platform.runLater(() -> {
                        activityContainer.getChildren().clear();

                        for (int i = 0; i < count; i++) {
                            Event event = events.get(i);
                            String action = formatEventAction(event);
                            String time = formatTimeAgo(event.getTimestamp());
                            String source = event.getResult() != null ? event.getResult() : "System";

                            VBox activityItem = createActivityItem(action, time, source);
                            activityContainer.getChildren().add(activityItem);

                            // Add separator between items (except last)
                            if (i < count - 1) {
                                Separator separator = new Separator();
                                separator.getStyleClass().add("profile-separator");
                                VBox.setMargin(separator, new Insets(0));
                                activityContainer.getChildren().add(separator);
                            }
                        }

                        // If no events, show empty state
                        if (count == 0) {
                            Label emptyLabel = new Label("No recent activity");
                            emptyLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");
                            activityContainer.getChildren().add(emptyLabel);
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };

        new Thread(task).start();
    }

    private String formatEventAction(Event event) {
        if (event.getEventType() == null)
            return "System Event";

        String type = event.getEventType().toString();
        switch (type) {
            case "MOTION":
                return "Motion Detected";
            case "DOOR_OPEN":
                return "Door Opened";
            case "WINDOW_BREACH":
                return "Window Sensor Triggered";
            case "SYSTEM_ARM":
                return "System Armed";
            case "SYSTEM_DISARM":
                return "System Disarmed";
            default:
                return type.replace("_", " ");
        }
    }

    private String formatTimeAgo(java.sql.Timestamp timestamp) {
        LocalDateTime eventTime = timestamp.toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();

        long minutes = ChronoUnit.MINUTES.between(eventTime, now);
        long hours = ChronoUnit.HOURS.between(eventTime, now);
        long days = ChronoUnit.DAYS.between(eventTime, now);

        if (minutes < 1)
            return "Just now";
        if (minutes < 60)
            return minutes + " minute" + (minutes > 1 ? "s" : "") + " ago";
        if (hours < 24)
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        if (days < 7)
            return days + " day" + (days > 1 ? "s" : "") + " ago";
        return days + " days ago";
    }

    private VBox createActivityItem(String action, String time, String location) {
        VBox item = new VBox();
        item.setSpacing(0);

        HBox content = new HBox();
        content.setSpacing(16);
        content.setAlignment(Pos.TOP_LEFT);

        // Icon
        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().addAll("profile-activity-icon-box");
        iconBox.setPadding(new Insets(8));

        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName("SHIELD");
        icon.setSize("16");
        icon.getStyleClass().add("profile-activity-icon");
        iconBox.getChildren().add(icon);

        // Content
        VBox textBox = new VBox();
        textBox.setSpacing(4);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        Label actionLabel = new Label(action);
        actionLabel.getStyleClass().add("profile-activity-action");

        HBox detailsBox = new HBox();
        detailsBox.setSpacing(12);
        detailsBox.setAlignment(Pos.CENTER_LEFT);

        FontAwesomeIconView clockIcon = new FontAwesomeIconView();
        clockIcon.setGlyphName("CLOCK_ALT");
        clockIcon.setSize("12");
        clockIcon.getStyleClass().add("profile-activity-clock-icon");

        Label timeLabel = new Label(time);
        timeLabel.getStyleClass().add("profile-activity-details");

        Label separator = new Label("•");
        separator.getStyleClass().add("profile-activity-details");

        Label locationLabel = new Label(location);
        locationLabel.getStyleClass().add("profile-activity-details");

        detailsBox.getChildren().addAll(clockIcon, timeLabel, separator, locationLabel);
        textBox.getChildren().addAll(actionLabel, detailsBox);

        content.getChildren().addAll(iconBox, textBox);
        item.getChildren().add(content);

        return item;
    }

    @FXML
    private void handleEditProfile() {
        ApplicationContext context = ApplicationContext.getInstance();
        User currentUser = context.getCurrentUser();
        Home currentHome = context.getCurrentHome();

        if (currentUser == null) {
            showAlert("Error", "No user logged in.");
            return;
        }

        // Create custom dialog
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText("Update your profile information");

        // Set button types
        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        // Create form
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        Label nameLabel = new Label("Full Name:");
        nameLabel.setStyle("-fx-font-weight: bold;");
        TextField nameField = new TextField(currentUser.getName());

        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-weight: bold;");
        TextField emailField = new TextField(currentUser.getEmail());

        Label addressLabel = new Label("Home Address:");
        addressLabel.setStyle("-fx-font-weight: bold;");
        TextField addressField = new TextField(
                currentHome != null ? currentHome.getAddress() : "");

        content.getChildren().addAll(nameLabel, nameField, emailLabel, emailField, addressLabel, addressField);
        dialog.getDialogPane().setContent(content);

        // Apply styles
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

        // Handle result
        dialog.showAndWait().ifPresent(result -> {
            if (result == saveButtonType) {
                String newName = nameField.getText().trim();
                String newEmail = emailField.getText().trim();
                String newAddress = addressField.getText().trim();

                // Validation
                if (newName.isEmpty() || newEmail.isEmpty()) {
                    showAlert("Validation Error", "Name and email are required.");
                    return;
                }

                if (!isValidEmail(newEmail)) {
                    showAlert("Validation Error", "Please enter a valid email address.");
                    return;
                }

                // Update in database
                Task<Boolean> updateTask = new Task<>() {
                    @Override
                    protected Boolean call() {
                        try {
                            UserDAO userDAO = context.getUserDAO();
                            HomeDAO homeDAO = context.getHomeDAO();

                            // Update user
                            currentUser.setName(newName);
                            currentUser.setEmail(newEmail);
                            userDAO.update(currentUser);

                            // Update home address if changed
                            if (currentHome != null && !newAddress.isEmpty()) {
                                currentHome.setAddress(newAddress);
                                homeDAO.update(currentHome);
                            }

                            return true;
                        } catch (Exception e) {
                            e.printStackTrace();
                            return false;
                        }
                    }
                };

                updateTask.setOnSucceeded(e -> {
                    if (updateTask.getValue()) {
                        showInfo("Success", "Profile updated successfully!");
                        // Reload profile data
                        loadProfileData();
                    } else {
                        showAlert("Error", "Failed to update profile.");
                    }
                });

                new Thread(updateTask).start();
            }
        });
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) activityContainer.getScene().getWindow();
            Scene scene = new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight());
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
