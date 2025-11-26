package com.example.controller;

import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.DeviceDAO;
import com.safenest.dao.TestLogDAO;
import com.safenest.model.Device;
import com.safenest.model.TestLog;
import com.safenest.model.User;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.animation.PauseTransition;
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
import javafx.util.Duration;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Random;

public class TestDevicesController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    @FXML
    private GridPane devicesGrid;

    @FXML
    private Button testAllBtn;

    @FXML
    private VBox testSummaryBox;

    @FXML
    private Label testSummaryTitle;

    @FXML
    private Label testSummaryMessage;

    private List<Device> devices;
    private Random random = new Random();

    @FXML
    public void initialize() {
        System.out.println("Test Devices initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("testdevices");
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Load devices
        loadDevices();
    }

    private void loadDevices() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    DeviceDAO deviceDAO = context.getDeviceDAO();

                    if (context.getCurrentHome() != null) {
                        devices = deviceDAO.findByHomeId(context.getCurrentHome().getHomeId());

                        Platform.runLater(() -> {
                            displayDevices();
                            testAllBtn.setDisable(devices.isEmpty());
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };

        new Thread(task).start();
    }

    private void displayDevices() {
        devicesGrid.getChildren().clear();

        if (devices.isEmpty()) {
            Label emptyLabel = new Label("No devices found. Add devices first.");
            emptyLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");
            devicesGrid.add(emptyLabel, 0, 0);
            return;
        }

        int row = 0;
        int col = 0;

        for (Device device : devices) {
            VBox deviceCard = createDeviceCard(device);
            devicesGrid.add(deviceCard, col, row);

            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
        }
    }

    private VBox createDeviceCard(Device device) {
        VBox card = new VBox(16);
        card.getStyleClass().add("device-card");
        card.setPadding(new Insets(20));
        card.setMaxWidth(Double.MAX_VALUE);

        // Header with icon and status
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().addAll("device-icon-box", getDeviceIconStyle(device.getDeviceType().toString()));
        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName(getDeviceIcon(device.getDeviceType().toString()));
        icon.setSize("24");
        icon.getStyleClass().add("device-icon-fa");
        iconBox.getChildren().add(icon);

        VBox info = new VBox(4);
        HBox.setHgrow(info, Priority.ALWAYS);
        Label nameLabel = new Label(device.getName());
        nameLabel.getStyleClass().add("device-name");
        Label locationLabel = new Label(device.getLocation());
        locationLabel.getStyleClass().add("device-location");
        info.getChildren().addAll(nameLabel, locationLabel);

        Label statusLabel = new Label("Ready");
        statusLabel.getStyleClass().addAll("status-badge", "status-online");

        header.getChildren().addAll(iconBox, info, statusLabel);

        // Device details
        VBox details = new VBox(8);
        details.getStyleClass().add("device-details");

        HBox typeRow = createDetailRow("Type", device.getDeviceType().toString());
        HBox statusRow = createDetailRow("Status", device.getStatus().toString());

        details.getChildren().addAll(typeRow, statusRow);

        // Separator
        Separator separator = new Separator();
        separator.getStyleClass().add("device-separator");

        // Test button
        Button testBtn = new Button();
        testBtn.setText("Test Device");
        testBtn.getStyleClass().add("device-action-btn");
        testBtn.setMaxWidth(Double.MAX_VALUE);
        testBtn.setOnAction(e -> handleTestDevice(device, testBtn, statusLabel));

        HBox btnBox = new HBox(testBtn);
        btnBox.setAlignment(Pos.CENTER);
        HBox.setHgrow(testBtn, Priority.ALWAYS);

        card.getChildren().addAll(header, details, separator, btnBox);

        return card;
    }

    private HBox createDetailRow(String label, String value) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label labelText = new Label(label + ":");
        labelText.getStyleClass().add("detail-label");

        Label valueText = new Label(value);
        valueText.getStyleClass().add("detail-value");
        HBox.setHgrow(valueText, Priority.ALWAYS);

        row.getChildren().addAll(labelText, valueText);
        return row;
    }

    private String getDeviceIcon(String type) {
        switch (type.toUpperCase()) {
            case "CAMERA":
                return "VIDEO_CAMERA";
            case "DOOR_SENSOR":
                return "DOOR_OPEN";
            case "WINDOW_SENSOR":
                return "WINDOW_MAXIMIZE";
            case "MOTION_SENSOR":
                return "STREET_VIEW";
            default:
                return "MICROCHIP";
        }
    }

    private String getDeviceIconStyle(String type) {
        switch (type.toUpperCase()) {
            case "CAMERA":
                return "device-icon-blue";
            case "DOOR_SENSOR":
                return "device-icon-orange";
            case "WINDOW_SENSOR":
                return "device-icon-purple";
            case "MOTION_SENSOR":
                return "device-icon-green";
            default:
                return "device-icon-blue";
        }
    }

    private void handleTestDevice(Device device, Button testBtn, Label statusLabel) {
        // Disable button and show testing state
        testBtn.setDisable(true);
        testBtn.setText("Testing...");
        statusLabel.setText("Testing");
        statusLabel.getStyleClass().removeAll("status-online", "status-offline");
        statusLabel.getStyleClass().add("status-warning");

        // Create progress dialog
        Dialog<Void> progressDialog = new Dialog<>();
        progressDialog.setTitle("Testing Device");
        progressDialog.setHeaderText("Testing " + device.getName());

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER);

        Label instructionLabel = new Label("Please perform a test action:");
        instructionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Label actionLabel = new Label(getTestInstruction(device.getDeviceType().toString()));
        actionLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280;");
        actionLabel.setWrapText(true);
        actionLabel.setMaxWidth(350);

        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(60, 60);

        Label statusText = new Label("Sending test signal...");
        statusText.setStyle("-fx-font-size: 12px; -fx-text-fill: #9ca3af;");

        content.getChildren().addAll(instructionLabel, actionLabel, progress, statusText);
        progressDialog.getDialogPane().setContent(content);
        progressDialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/example/styles.css").toExternalForm());

        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        progressDialog.getDialogPane().getButtonTypes().add(cancelButton);

        // Show dialog
        progressDialog.show();

        // Simulate test in background
        Task<Boolean> testTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                // Step 1: Sending signal (1 second)
                Thread.sleep(1000);
                Platform.runLater(() -> statusText.setText("Waiting for device response..."));

                // Step 2: Waiting for response (2 seconds)
                Thread.sleep(2000);

                // Simulate random test result (80% success rate)
                boolean detected = random.nextInt(100) < 80;

                Platform.runLater(() -> {
                    if (detected) {
                        statusText.setText("Device detected!");
                    } else {
                        statusText.setText("No response from device");
                    }
                });

                Thread.sleep(500);
                return detected;
            }
        };

        testTask.setOnSucceeded(e -> {
            boolean detected = testTask.getValue();
            progressDialog.close();

            // Log the test
            logTest(device, detected);

            // Update UI
            updateDeviceTestResult(device, testBtn, statusLabel, detected);

            // Show result dialog
            showTestResult(device, detected);
        });

        testTask.setOnFailed(e -> {
            progressDialog.close();
            testBtn.setDisable(false);
            testBtn.setText("Test Device");
            statusLabel.setText("Ready");
            statusLabel.getStyleClass().removeAll("status-warning");
            statusLabel.getStyleClass().add("status-online");
            showAlert("Test Failed", "An error occurred during testing.");
        });

        progressDialog.setOnCloseRequest(e -> {
            if (testTask.isRunning()) {
                testTask.cancel();
                testBtn.setDisable(false);
                testBtn.setText("Test Device");
                statusLabel.setText("Ready");
                statusLabel.getStyleClass().removeAll("status-warning");
                statusLabel.getStyleClass().add("status-online");
            }
        });

        new Thread(testTask).start();
    }

    private String getTestInstruction(String deviceType) {
        switch (deviceType.toUpperCase()) {
            case "CAMERA":
                return "Move in front of the camera to test motion detection.";
            case "DOOR_SENSOR":
                return "Open the door to trigger the sensor.";
            case "WINDOW_SENSOR":
                return "Open the window to trigger the sensor.";
            case "MOTION_SENSOR":
                return "Walk in front of the motion sensor.";
            default:
                return "Trigger the device to test its response.";
        }
    }

    private void updateDeviceTestResult(Device device, Button testBtn, Label statusLabel, boolean detected) {
        testBtn.setDisable(false);
        testBtn.setText("Test Again");

        if (detected) {
            statusLabel.setText("Detected");
            statusLabel.getStyleClass().removeAll("status-warning", "status-offline");
            statusLabel.getStyleClass().add("status-success");
        } else {
            statusLabel.setText("Not Detected");
            statusLabel.getStyleClass().removeAll("status-warning", "status-online");
            statusLabel.getStyleClass().add("status-offline");
        }

        // Auto-reset status after 5 seconds
        PauseTransition pause = new PauseTransition(Duration.seconds(5));
        pause.setOnFinished(e -> {
            statusLabel.setText("Ready");
            statusLabel.getStyleClass().removeAll("status-success", "status-offline");
            statusLabel.getStyleClass().add("status-online");
            testBtn.setText("Test Device");
        });
        pause.play();
    }

    private void showTestResult(Device device, boolean detected) {
        Alert alert = new Alert(detected ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING);
        alert.setTitle("Test Result");
        alert.setHeaderText(device.getName());

        if (detected) {
            alert.setContentText(
                    "✓ Device responded successfully!\n\nThe device is working properly and detected the test action.");
        } else {
            alert.setContentText(
                    "✗ Device did not respond\n\nThe device may be offline or not configured properly. Please check the device connection.");
        }

        alert.showAndWait();
    }

    private void logTest(Device device, boolean detected) {
        Task<Void> logTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    TestLogDAO testLogDAO = context.getTestLogDAO();
                    User currentUser = context.getCurrentUser();

                    TestLog log = new TestLog();
                    log.setDeviceId(device.getDeviceId());
                    log.setTestType("CALIBRATION_TEST");
                    log.setTestResult(detected ? "DETECTED" : "NOT_DETECTED");
                    log.setDetails(detected ? "Device responded to test signal" : "No response from device");
                    log.setTestedBy(currentUser.getUserId());
                    log.setTestedAt(new Timestamp(System.currentTimeMillis()));

                    testLogDAO.create(log);
                    System.out.println("Test logged for device: " + device.getName());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };

        new Thread(logTask).start();
    }

    @FXML
    private void handleTestAll() {
        // TODO: Implement test all functionality
        showInfo("Test All", "Testing all devices sequentially...");
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/devices.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) devicesGrid.getScene().getWindow();
            Scene scene = new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight());
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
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
