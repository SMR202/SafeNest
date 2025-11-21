package com.example.controller;

import com.example.model.Device;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DevicesController {

    @FXML
    private Button userProfileBtn;
    @FXML
    private HBox securityStatusBox;
    @FXML
    private Label securityModeLabel;

    // Navigation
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

    // Tabs
    @FXML
    private Button tabAll;
    @FXML
    private Button tabCameras;
    @FXML
    private Button tabDoors;
    @FXML
    private Button tabWindows;
    @FXML
    private Button tabMotion;

    // Devices Grid
    @FXML
    private GridPane devicesGrid;

    private List<Device> allDevices = new ArrayList<>();
    private String currentFilter = "all";

    @FXML
    public void initialize() {
        System.out.println("Devices screen initialized");
        initializeDevices();
        populateDevices();
    }

    private void initializeDevices() {
        allDevices.add(new Device("1", "Front Door Camera", "camera", "Entrance", "online", true, null, "2 min ago"));
        allDevices.add(new Device("2", "Backyard Camera", "camera", "Garden", "online", true, null, "5 min ago"));
        allDevices
                .add(new Device("3", "Living Room Camera", "camera", "Interior", "online", false, null, "1 hour ago"));
        allDevices.add(new Device("4", "Driveway Camera", "camera", "Exterior", "online", true, null, "1 min ago"));
        allDevices.add(new Device("5", "Front Door Sensor", "door", "Entrance", "online", true, 85, "3 min ago"));
        allDevices.add(new Device("6", "Back Door Sensor", "door", "Kitchen", "online", true, 92, "10 min ago"));
        allDevices
                .add(new Device("7", "Living Room Window", "window", "Living Room", "online", true, 78, "15 min ago"));
        allDevices.add(new Device("8", "Bedroom Window", "window", "Bedroom", "online", true, 65, "5 min ago"));
        allDevices.add(new Device("9", "Front Yard Motion", "motion", "Exterior", "online", true, 95, "2 min ago"));
        allDevices.add(new Device("10", "Garage Motion", "motion", "Garage", "online", true, 88, "30 min ago"));
        allDevices.add(new Device("11", "Hallway Motion", "motion", "Interior", "offline", false, 12, "2 days ago"));
        allDevices.add(new Device("12", "Side Gate Sensor", "door", "Exterior", "online", true, 71, "1 hour ago"));
    }

    private void populateDevices() {
        devicesGrid.getChildren().clear();

        List<Device> filtered = currentFilter.equals("all")
                ? allDevices
                : allDevices.stream()
                        .filter(d -> d.getType().equals(currentFilter))
                        .collect(Collectors.toList());

        int col = 0;
        int row = 0;

        for (Device device : filtered) {
            VBox deviceCard = createDeviceCard(device);
            devicesGrid.add(deviceCard, col, row);
            GridPane.setHgrow(deviceCard, Priority.ALWAYS);
            GridPane.setFillWidth(deviceCard, true);

            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createDeviceCard(Device device) {
        VBox card = new VBox();
        card.getStyleClass().add("device-card");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPadding(new Insets(20));
        card.setSpacing(16);

        // Header with icon and menu
        HBox header = new HBox();
        header.setSpacing(12);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().addAll("device-icon-box",
                device.getStatus().equals("online") ? "device-icon-online" : "device-icon-offline");
        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName(getDeviceIcon(device.getType()));
        icon.setSize("20");
        icon.getStyleClass().add("device-icon-fa");
        iconBox.getChildren().add(icon);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button menuBtn = new Button();
        menuBtn.getStyleClass().addAll("icon-btn", "menu-btn");
        FontAwesomeIconView menuIcon = new FontAwesomeIconView();
        menuIcon.setGlyphName("ELLIPSIS_V");
        menuIcon.setSize("16");
        menuIcon.getStyleClass().add("menu-icon");
        menuBtn.setGraphic(menuIcon);

        header.getChildren().addAll(iconBox, spacer, menuBtn);

        // Device name and location
        Label nameLabel = new Label(device.getName());
        nameLabel.getStyleClass().add("device-name");

        Label locationLabel = new Label(device.getLocation());
        locationLabel.getStyleClass().add("device-location");

        // Status row
        HBox statusRow = new HBox();
        statusRow.setSpacing(8);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        FontAwesomeIconView statusIcon = new FontAwesomeIconView();
        statusIcon.setGlyphName("POWER_OFF");
        statusIcon.setSize("16");
        statusIcon.getStyleClass()
                .add(device.getStatus().equals("online") ? "status-icon-online" : "status-icon-offline");

        Label statusTextLabel = new Label("Status");
        statusTextLabel.getStyleClass().add("device-info-label");

        Region statusSpacer = new Region();
        HBox.setHgrow(statusSpacer, Priority.ALWAYS);

        Label statusBadge = new Label(device.getStatus());
        statusBadge.getStyleClass().addAll("status-badge",
                device.getStatus().equals("online") ? "status-badge-online" : "status-badge-offline");

        statusRow.getChildren().addAll(statusIcon, statusTextLabel, statusSpacer, statusBadge);

        // Battery row (if applicable)
        VBox infoBox = new VBox(12);
        infoBox.getChildren().add(statusRow);

        if (device.getBattery() != null) {
            HBox batteryRow = new HBox();
            batteryRow.setSpacing(8);
            batteryRow.setAlignment(Pos.CENTER_LEFT);

            FontAwesomeIconView batteryIcon = new FontAwesomeIconView();
            batteryIcon.setGlyphName(device.getBattery() < 20 ? "BATTERY_EMPTY" : "BATTERY_FULL");
            batteryIcon.setSize("16");
            batteryIcon.getStyleClass().add(device.getBattery() < 20 ? "battery-icon-low" : "battery-icon");

            Label batteryTextLabel = new Label("Battery");
            batteryTextLabel.getStyleClass().add("device-info-label");

            Region batterySpacer = new Region();
            HBox.setHgrow(batterySpacer, Priority.ALWAYS);

            Label batteryValue = new Label(device.getBattery() + "%");
            batteryValue.getStyleClass().add("device-info-value");

            batteryRow.getChildren().addAll(batteryIcon, batteryTextLabel, batterySpacer, batteryValue);
            infoBox.getChildren().add(batteryRow);
        }

        // Separator
        Separator separator = new Separator();
        separator.getStyleClass().add("device-separator");

        // Enable device toggle
        HBox toggleRow = new HBox();
        toggleRow.setSpacing(12);
        toggleRow.setAlignment(Pos.CENTER_LEFT);

        Label toggleLabel = new Label("Enable device");
        toggleLabel.getStyleClass().add("device-toggle-label");

        Region toggleSpacer = new Region();
        HBox.setHgrow(toggleSpacer, Priority.ALWAYS);

        ToggleButton toggleSwitch = new ToggleButton();
        toggleSwitch.setSelected(device.isEnabled());
        toggleSwitch.getStyleClass().add("device-toggle-switch");
        toggleSwitch.setMaxWidth(44);
        toggleSwitch.setMinWidth(44);
        toggleSwitch.setPrefWidth(44);
        toggleSwitch.setMaxHeight(24);
        toggleSwitch.setMinHeight(24);
        toggleSwitch.setPrefHeight(24);
        toggleSwitch.setOnAction(e -> {
            device.setEnabled(toggleSwitch.isSelected());
            System.out.println("Device " + device.getName() + " enabled: " + device.isEnabled());
        });

        toggleRow.getChildren().addAll(toggleLabel, toggleSpacer, toggleSwitch); // Last active
        Label lastActiveLabel = new Label("Last active: " + device.getLastActive());
        lastActiveLabel.getStyleClass().add("device-last-active");

        card.getChildren().addAll(header, nameLabel, locationLabel, infoBox, separator, toggleRow, lastActiveLabel);

        return card;
    }

    private String getDeviceIcon(String type) {
        switch (type) {
            case "camera":
                return "VIDEO_CAMERA";
            case "door":
                return "SIGN_IN";
            case "window":
                return "SQUARE_ALT";
            case "motion":
                return "WIFI";
            default:
                return "CIRCLE";
        }
    }

    // Tab handlers
    @FXML
    private void handleTabAll() {
        setActiveTab("all");
    }

    @FXML
    private void handleTabCameras() {
        setActiveTab("camera");
    }

    @FXML
    private void handleTabDoors() {
        setActiveTab("door");
    }

    @FXML
    private void handleTabWindows() {
        setActiveTab("window");
    }

    @FXML
    private void handleTabMotion() {
        setActiveTab("motion");
    }

    private void setActiveTab(String filter) {
        currentFilter = filter;

        // Remove active class from all tabs
        tabAll.getStyleClass().remove("tab-btn-active");
        tabCameras.getStyleClass().remove("tab-btn-active");
        tabDoors.getStyleClass().remove("tab-btn-active");
        tabWindows.getStyleClass().remove("tab-btn-active");
        tabMotion.getStyleClass().remove("tab-btn-active");

        // Add active class to selected tab
        switch (filter) {
            case "all":
                tabAll.getStyleClass().add("tab-btn-active");
                break;
            case "camera":
                tabCameras.getStyleClass().add("tab-btn-active");
                break;
            case "door":
                tabDoors.getStyleClass().add("tab-btn-active");
                break;
            case "window":
                tabWindows.getStyleClass().add("tab-btn-active");
                break;
            case "motion":
                tabMotion.getStyleClass().add("tab-btn-active");
                break;
        }

        populateDevices();
        System.out.println("Filter changed to: " + filter);
    }

    // Navigation handlers
    @FXML
    private void handleDashboard() {
        navigateTo("/com/example/dashboard.fxml", "SafeNest - Dashboard");
    }

    @FXML
    private void handleAlerts() {
        System.out.println("Navigate to Alerts");
    }

    @FXML
    private void handleSchedules() {
        System.out.println("Navigate to Schedules");
    }

    @FXML
    private void handleHistory() {
        System.out.println("Navigate to History");
    }

    @FXML
    private void handleAddDevice() {
        System.out.println("Navigate to Add Device");
    }

    @FXML
    private void handleSettings() {
        System.out.println("Navigate to Settings");
    }

    @FXML
    private void handleLogout() {
        System.out.println("Logout clicked");
    }

    @FXML
    private void handleProfileClick() {
        System.out.println("Profile clicked");
    }

    private void navigateTo(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Scene scene = new Scene(root, 1400, 800);
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            Stage stage = (Stage) devicesBtn.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
