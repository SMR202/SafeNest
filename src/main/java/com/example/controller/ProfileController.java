package com.example.controller;

import com.example.util.SecurityModeManager;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;

public class ProfileController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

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

        // Populate recent activity
        populateRecentActivity();
    }

    private void populateRecentActivity() {
        String[][] activities = {
                { "Armed Away", "2 hours ago", "Mobile App" },
                { "Disarmed System", "8 hours ago", "Keypad" },
                { "Added Device", "1 day ago", "Web Dashboard" },
                { "Updated Settings", "3 days ago", "Mobile App" },
                { "Armed Home", "4 days ago", "Schedule" }
        };

        for (int i = 0; i < activities.length; i++) {
            VBox activityItem = createActivityItem(activities[i][0], activities[i][1], activities[i][2]);
            activityContainer.getChildren().add(activityItem);

            // Add separator between items (except last)
            if (i < activities.length - 1) {
                Separator separator = new Separator();
                separator.getStyleClass().add("profile-separator");
                VBox.setMargin(separator, new Insets(0));
                activityContainer.getChildren().add(separator);
            }
        }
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
