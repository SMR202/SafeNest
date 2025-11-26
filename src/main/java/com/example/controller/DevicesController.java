package com.example.controller;

import com.example.mappers.DeviceMapper;
import com.example.model.Device;
import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.model.Home;
import com.safenest.model.enums.DeviceStatus;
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
import javafx.geometry.Side;
import java.util.Optional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DevicesController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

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

    // Stat labels
    @FXML
    private Label totalDevicesLabel;
    @FXML
    private Label onlineDevicesLabel;
    @FXML
    private Label offlineDevicesLabel;

    private List<Device> allDevices = new ArrayList<>();
    private String currentFilter = "all";

    @FXML
    public void initialize() {
        System.out.println("Devices screen initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("devices");
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Load devices from database
        loadDevicesFromDatabase();
    }

    /**
     * Loads devices from database in background thread.
     */
    private void loadDevicesFromDatabase() {
        Task<List<Device>> loadTask = new Task<>() {
            @Override
            protected List<Device> call() throws Exception {
                ApplicationContext ctx = ApplicationContext.getInstance();
                Home currentHome = ctx.getCurrentHome();

                if (currentHome == null) {
                    System.err.println("⚠️ No home loaded!");
                    return new ArrayList<>();
                }

                // Load devices from database and convert to frontend model
                List<com.safenest.model.Device> backendDevices = ctx.getDeviceDAO()
                        .findByHomeId(currentHome.getHomeId());
                List<Device> frontendDevices = new ArrayList<>();

                for (com.safenest.model.Device backendDevice : backendDevices) {
                    frontendDevices.add(DeviceMapper.toFrontendDevice(backendDevice));
                }

                return frontendDevices;
            }

            @Override
            protected void succeeded() {
                allDevices = getValue();
                System.out.println("✅ Loaded " + allDevices.size() + " devices from database");
                updateStats();
                populateDevices();
            }

            @Override
            protected void failed() {
                System.err.println("❌ Failed to load devices: " + getException().getMessage());
                getException().printStackTrace();
                // Show empty state or error message
                allDevices = new ArrayList<>();
                populateDevices();
            }
        };

        new Thread(loadTask).start();
    }

    /**
     * Updates stat labels based on current device list.
     */
    private void updateStats() {
        int total = allDevices.size();
        int online = (int) allDevices.stream().filter(d -> "online".equals(d.getStatus())).count();
        int offline = total - online;

        if (totalDevicesLabel != null)
            totalDevicesLabel.setText(String.valueOf(total));
        if (onlineDevicesLabel != null)
            onlineDevicesLabel.setText(String.valueOf(online));
        if (offlineDevicesLabel != null)
            offlineDevicesLabel.setText(String.valueOf(offline));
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
        menuBtn.setOnAction(e -> showDeviceMenu(device, menuBtn));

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
            boolean newEnabledState = toggleSwitch.isSelected();
            device.setEnabled(newEnabledState);

            // Update device status in the frontend model
            String newStatus = newEnabledState ? "online" : "offline";
            device.setStatus(newStatus);

            System.out.println(
                    "Device " + device.getName() + " enabled: " + device.isEnabled() + " status: " + newStatus);

            // Update UI immediately
            statusBadge.setText(newStatus);
            statusBadge.getStyleClass().clear();
            statusBadge.getStyleClass().addAll("status-badge",
                    newEnabledState ? "status-badge-online" : "status-badge-offline");
            statusIcon.getStyleClass().clear();
            statusIcon.getStyleClass().add(newEnabledState ? "status-icon-online" : "status-icon-offline");

            // Update stats
            updateStats();

            // Persist to database in background
            updateDeviceStatusInDatabase(device, newEnabledState);
        });

        toggleRow.getChildren().addAll(toggleLabel, toggleSpacer, toggleSwitch);

        // Last active
        Label lastActiveLabel = new Label("Last active: " + device.getLastActive());
        lastActiveLabel.getStyleClass().add("device-last-active");

        // Settings button
        Button settingsBtn = new Button("Configure Settings");
        settingsBtn.getStyleClass().add("secondary-btn");
        settingsBtn.setMaxWidth(Double.MAX_VALUE);
        settingsBtn.setOnAction(e -> handleConfigureDevice(device));

        card.getChildren().addAll(header, nameLabel, locationLabel, infoBox, separator, toggleRow, lastActiveLabel,
                settingsBtn);

        return card;
    }

    private void showDeviceMenu(Device device, Button anchor) {
        ContextMenu menu = new ContextMenu();

        MenuItem removeItem = new MenuItem("Remove device");
        removeItem.setOnAction(e -> confirmAndRemoveDevice(device));

        menu.getItems().add(removeItem);

        // Show the menu under the button
        menu.show(anchor, Side.BOTTOM, 0, 0);
    }

    private void confirmAndRemoveDevice(Device device) {
        if (device == null) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Remove device");
        confirm.setHeaderText("Remove \"" + device.getName() + "\"?");
        confirm.setContentText("This will deregister the device from your SafeNest system.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) {
            return; // user cancelled
        }

        Task<Boolean> deleteTask = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext ctx = ApplicationContext.getInstance();
                    int deviceId = Integer.parseInt(device.getId());
                    return ctx.getDeviceDAO().delete(deviceId);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    return false;
                }
            }
        };

        deleteTask.setOnSucceeded(ev -> {
            Boolean success = deleteTask.getValue();
            if (Boolean.TRUE.equals(success)) {
                // Log device removal
                logDeviceAction(Integer.parseInt(device.getId()), "DEVICE_REMOVED",
                        "Device '" + device.getName() + "' was removed from the system");

                // Remove from local list
                allDevices.removeIf(d -> d.getId().equals(device.getId()));

                // Rebuild grid and update stats
                populateDevices();
                updateStats();

                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Device removed");
                info.setHeaderText(null);
                info.setContentText("The device has been removed successfully.");
                info.showAndWait();
            } else {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Error");
                err.setHeaderText("Failed to remove device");
                err.setContentText("An error occurred while removing the device. Please try again.");
                err.showAndWait();
            }
        });

        deleteTask.setOnFailed(ev -> {
            deleteTask.getException().printStackTrace();
            Alert err = new Alert(Alert.AlertType.ERROR);
            err.setTitle("Error");
            err.setHeaderText("Failed to remove device");
            err.setContentText(deleteTask.getException().getMessage());
            err.showAndWait();
        });

        new Thread(deleteTask, "delete-device-task").start();
    }

    private void handleConfigureDevice(Device device) {
        if (device == null) {
            return;
        }

        // Check if device is offline
        if (device.getStatus().equals("offline")) {
            Alert warning = new Alert(Alert.AlertType.WARNING);
            warning.setTitle("Device Offline");
            warning.setHeaderText("Cannot configure offline device");
            warning.setContentText("The device \"" + device.getName()
                    + "\" is currently offline. Settings will be queued and applied when the device comes online.");
            warning.showAndWait();
            // In a real system, we would queue the settings change here
            return;
        }

        // Load the actual device from database to get settings
        Task<Object> loadTask = new Task<>() {
            @Override
            protected Object call() throws Exception {
                ApplicationContext ctx = ApplicationContext.getInstance();
                int deviceId = Integer.parseInt(device.getId());

                // Load Camera or Sensor based on type
                String deviceType = device.getType().toLowerCase();
                if (deviceType.equals("camera")) {
                    return ctx.getCameraDAO().findByDeviceId(deviceId);
                } else if (deviceType.equals("motion") || deviceType.equals("door") || deviceType.equals("window")) {
                    return ctx.getSensorDAO().findByDeviceId(deviceId);
                }
                return null;
            }
        };

        loadTask.setOnSucceeded(e -> {
            Object deviceObj = loadTask.getValue();
            if (deviceObj instanceof com.safenest.model.Camera) {
                showCameraSettingsDialog((com.safenest.model.Camera) deviceObj, device);
            } else if (deviceObj instanceof com.safenest.model.Sensor) {
                showSensorSettingsDialog((com.safenest.model.Sensor) deviceObj, device);
            } else {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Error");
                error.setHeaderText("Device type not supported");
                error.setContentText("Cannot configure settings for this device type.");
                error.showAndWait();
            }
        });

        loadTask.setOnFailed(e -> {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error");
            error.setHeaderText("Failed to load device");
            error.setContentText(loadTask.getException().getMessage());
            error.showAndWait();
        });

        new Thread(loadTask, "load-device-task").start();
    }

    private void showCameraSettingsDialog(com.safenest.model.Camera camera, Device deviceDisplay) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Configure Camera Settings");
        dialog.setHeaderText("Camera: " + deviceDisplay.getName());

        // Create form grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Resolution field
        Label resolutionLabel = new Label("Resolution:");
        ComboBox<String> resolutionCombo = new ComboBox<>();
        resolutionCombo.getItems().addAll("720p", "1080p", "4K", "8K");
        resolutionCombo.setValue(camera.getResolution() != null ? camera.getResolution() : "1080p");
        resolutionCombo.setMaxWidth(Double.MAX_VALUE);

        // Recording Mode field
        Label modeLabel = new Label("Recording Mode:");
        ComboBox<String> modeCombo = new ComboBox<>();
        modeCombo.getItems().addAll("Continuous", "Motion Detection", "Scheduled");
        modeCombo.setValue(camera.getRecordingMode() != null ? camera.getRecordingMode() : "Motion Detection");
        modeCombo.setMaxWidth(Double.MAX_VALUE);

        grid.add(resolutionLabel, 0, 0);
        grid.add(resolutionCombo, 1, 0);
        grid.add(modeLabel, 0, 1);
        grid.add(modeCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String newResolution = resolutionCombo.getValue();
                String newMode = modeCombo.getValue();

                // Validation
                if (newResolution == null || newResolution.isEmpty()) {
                    Platform.runLater(() -> {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Validation Error");
                        error.setHeaderText("Invalid Settings");
                        error.setContentText("Resolution is required.");
                        error.showAndWait();
                    });
                    return false;
                }

                // Update camera object
                camera.setResolution(newResolution);
                camera.setRecordingMode(newMode);

                // Save to database
                Task<Boolean> updateTask = new Task<>() {
                    @Override
                    protected Boolean call() {
                        ApplicationContext ctx = ApplicationContext.getInstance();
                        return ctx.getCameraDAO().update(camera);
                    }
                };

                updateTask.setOnSucceeded(ev -> {
                    if (Boolean.TRUE.equals(updateTask.getValue())) {
                        // Log the configuration change
                        logConfigurationChange(camera.getDeviceId(), "Camera",
                                "Resolution: " + newResolution + ", Mode: " + newMode);

                        // Show success
                        Alert success = new Alert(Alert.AlertType.INFORMATION);
                        success.setTitle("Settings Updated");
                        success.setHeaderText("Camera settings saved successfully");
                        success.setContentText("The new settings have been applied to " + deviceDisplay.getName());
                        success.showAndWait();
                    } else {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Error");
                        error.setHeaderText("Failed to save settings");
                        error.setContentText("An error occurred while saving the settings.");
                        error.showAndWait();
                    }
                });

                updateTask.setOnFailed(ev -> {
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setTitle("Error");
                    error.setHeaderText("Failed to save settings");
                    error.setContentText(updateTask.getException().getMessage());
                    error.showAndWait();
                });

                new Thread(updateTask, "update-camera-task").start();
                return true;
            }
            return false;
        });

        dialog.showAndWait();
    }

    private void showSensorSettingsDialog(com.safenest.model.Sensor sensor, Device deviceDisplay) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Configure Sensor Settings");
        dialog.setHeaderText("Sensor: " + deviceDisplay.getName());

        // Create form grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // Sensitivity field (0-100)
        Label sensitivityLabel = new Label("Sensitivity (0-100):");
        Slider sensitivitySlider = new Slider(0, 100, sensor.getSensitivity());
        sensitivitySlider.setShowTickLabels(true);
        sensitivitySlider.setShowTickMarks(true);
        sensitivitySlider.setMajorTickUnit(25);
        sensitivitySlider.setBlockIncrement(10);
        Label sensitivityValue = new Label(String.valueOf((int) sensitivitySlider.getValue()));
        sensitivitySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            sensitivityValue.setText(String.valueOf(newVal.intValue()));
        });

        HBox sensitivityBox = new HBox(10, sensitivitySlider, sensitivityValue);
        sensitivityBox.setAlignment(Pos.CENTER_LEFT);

        // Threshold field
        Label thresholdLabel = new Label("Threshold:");
        Spinner<Double> thresholdSpinner = new Spinner<>(0.0, 100.0, sensor.getThreshold(), 0.1);
        thresholdSpinner.setEditable(true);
        thresholdSpinner.setMaxWidth(150);

        grid.add(sensitivityLabel, 0, 0);
        grid.add(sensitivityBox, 1, 0);
        grid.add(thresholdLabel, 0, 1);
        grid.add(thresholdSpinner, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                int newSensitivity = (int) sensitivitySlider.getValue();
                double newThreshold = thresholdSpinner.getValue();

                // Validation
                if (newSensitivity < 0 || newSensitivity > 100) {
                    Platform.runLater(() -> {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Validation Error");
                        error.setHeaderText("Invalid Settings");
                        error.setContentText("Sensitivity must be between 0 and 100.");
                        error.showAndWait();
                    });
                    return false;
                }

                if (newThreshold < 0) {
                    Platform.runLater(() -> {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Validation Error");
                        error.setHeaderText("Invalid Settings");
                        error.setContentText("Threshold must be a positive value.");
                        error.showAndWait();
                    });
                    return false;
                }

                // Update sensor object
                sensor.setSensitivity(newSensitivity);
                sensor.setThreshold((float) newThreshold);

                // Save to database
                Task<Boolean> updateTask = new Task<>() {
                    @Override
                    protected Boolean call() {
                        ApplicationContext ctx = ApplicationContext.getInstance();
                        return ctx.getSensorDAO().update(sensor);
                    }
                };

                updateTask.setOnSucceeded(ev -> {
                    if (Boolean.TRUE.equals(updateTask.getValue())) {
                        // Log the configuration change
                        logConfigurationChange(sensor.getDeviceId(), "Sensor",
                                "Sensitivity: " + newSensitivity + ", Threshold: " + newThreshold);

                        // Show success
                        Alert success = new Alert(Alert.AlertType.INFORMATION);
                        success.setTitle("Settings Updated");
                        success.setHeaderText("Sensor settings saved successfully");
                        success.setContentText("The new settings have been applied to " + deviceDisplay.getName());
                        success.showAndWait();
                    } else {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Error");
                        error.setHeaderText("Failed to save settings");
                        error.setContentText("An error occurred while saving the settings.");
                        error.showAndWait();
                    }
                });

                updateTask.setOnFailed(ev -> {
                    Alert error = new Alert(Alert.AlertType.ERROR);
                    error.setTitle("Error");
                    error.setHeaderText("Failed to save settings");
                    error.setContentText(updateTask.getException().getMessage());
                    error.showAndWait();
                });

                new Thread(updateTask, "update-sensor-task").start();
                return true;
            }
            return false;
        });

        dialog.showAndWait();
    }

    private void logConfigurationChange(int deviceId, String deviceType, String details) {
        Task<Void> logTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext ctx = ApplicationContext.getInstance();
                    com.safenest.model.Event event = new com.safenest.model.Event();
                    event.setDeviceId(deviceId);
                    event.setUserId(ctx.getCurrentUser().getUserId());
                    event.setEventType(com.safenest.model.enums.EventType.CONFIG_CHANGE);
                    event.setSeverity(com.safenest.model.enums.Severity.LOW);
                    event.setResult(deviceType + " settings updated: " + details);
                    event.setTimestamp(new java.sql.Timestamp(System.currentTimeMillis()));
                    ctx.getEventDAO().create(event);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                return null;
            }
        };

        new Thread(logTask, "log-config-task").start();
    }

    private void logDeviceAction(int deviceId, String eventTypeStr, String details) {
        Task<Void> logTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext ctx = ApplicationContext.getInstance();
                    com.safenest.model.Event event = new com.safenest.model.Event();
                    event.setDeviceId(deviceId);
                    event.setUserId(ctx.getCurrentUser().getUserId());
                    event.setEventType(com.safenest.model.enums.EventType.valueOf(eventTypeStr));
                    event.setSeverity(com.safenest.model.enums.Severity.MEDIUM);
                    event.setResult(details);
                    event.setTimestamp(new java.sql.Timestamp(System.currentTimeMillis()));
                    ctx.getEventDAO().create(event);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                return null;
            }
        };

        new Thread(logTask, "log-device-action").start();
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

    /**
     * Updates device status in database when toggle is changed.
     */
    private void updateDeviceStatusInDatabase(Device frontendDevice, boolean enabled) {
        Task<Void> updateTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                ApplicationContext ctx = ApplicationContext.getInstance();
                Home currentHome = ctx.getCurrentHome();

                if (currentHome == null) {
                    System.err.println("\u26a0\ufe0f No home loaded!");
                    return null;
                }

                // Convert frontend device to backend device
                com.safenest.model.Device backendDevice = DeviceMapper.toBackendDevice(frontendDevice,
                        currentHome.getHomeId());

                // Update status based on enabled state
                backendDevice.setStatus(enabled ? DeviceStatus.ONLINE : DeviceStatus.OFFLINE);

                // Update in database
                boolean success = ctx.getDeviceDAO().update(backendDevice);

                if (success) {
                    System.out.println("\u2705 Device status updated in database: " + frontendDevice.getName() + " -> "
                            + (enabled ? "ONLINE" : "OFFLINE"));
                } else {
                    System.err.println("\u274c Failed to update device status in database");
                }

                return null;
            }

            @Override
            protected void failed() {
                System.err.println("\u274c Error updating device status: " + getException().getMessage());
                getException().printStackTrace();
            }
        };

        new Thread(updateTask).start();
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
        navigateTo("/com/example/adddevice.fxml", "SafeNest - Add Device");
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

            Stage stage = (Stage) devicesGrid.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle(title);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
