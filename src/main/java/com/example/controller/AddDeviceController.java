package com.example.controller;

import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.CameraDAO;
import com.safenest.dao.SensorDAO;
import com.safenest.model.Camera;
import com.safenest.model.Sensor;
import com.safenest.model.enums.DeviceStatus;
import com.safenest.model.enums.DeviceType;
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

public class AddDeviceController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    // Progress Steps
    @FXML
    private HBox progressStepsBox;

    // Content Container
    @FXML
    private VBox stepContentContainer;

    private String currentStep = "select"; // select, configure, connect, complete
    private String selectedDeviceType = "";
    private String selectedDeviceName = "";

    // Form data
    private String deviceName = "";
    private String deviceLocation = "";
    private String deviceZone = "";

    @FXML
    public void initialize() {
        System.out.println("AddDevice initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("devices");
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Build progress steps
        buildProgressSteps();

        // Show select type step
        showSelectTypeStep();
    }

    private void buildProgressSteps() {
        progressStepsBox.getChildren().clear();

        String[] steps = { "Select Type", "Configure", "Connect", "Complete" };
        String[] stepIds = { "select", "configure", "connect", "complete" };

        for (int i = 0; i < steps.length; i++) {
            // Step circle and label
            VBox stepBox = new VBox();
            stepBox.setAlignment(Pos.CENTER);
            stepBox.setSpacing(8);

            StackPane circle = new StackPane();
            circle.getStyleClass().add("progress-step-circle");

            int currentIndex = getCurrentStepIndex(currentStep);
            int stepIndex = i;

            if (stepIndex < currentIndex) {
                // Completed step
                circle.getStyleClass().add("progress-step-completed");
                FontAwesomeIconView checkIcon = new FontAwesomeIconView();
                checkIcon.setGlyphName("CHECK");
                checkIcon.setSize("16");
                checkIcon.getStyleClass().add("progress-step-icon");
                circle.getChildren().add(checkIcon);
            } else if (stepIndex == currentIndex) {
                // Current step
                circle.getStyleClass().add("progress-step-current");
                Label numLabel = new Label(String.valueOf(i + 1));
                numLabel.getStyleClass().add("progress-step-number");
                circle.getChildren().add(numLabel);
            } else {
                // Future step
                circle.getStyleClass().add("progress-step-future");
                Label numLabel = new Label(String.valueOf(i + 1));
                numLabel.getStyleClass().add("progress-step-number");
                circle.getChildren().add(numLabel);
            }

            Label stepLabel = new Label(steps[i]);
            stepLabel.getStyleClass().add("progress-step-label");

            stepBox.getChildren().addAll(circle, stepLabel);

            progressStepsBox.getChildren().add(stepBox);

            // Add connector line between steps
            if (i < steps.length - 1) {
                Region connector = new Region();
                connector.getStyleClass().add("progress-connector");
                if (stepIndex < currentIndex) {
                    connector.getStyleClass().add("progress-connector-completed");
                }
                HBox.setHgrow(connector, Priority.ALWAYS);
                connector.setMaxHeight(2);
                VBox.setMargin(connector, new Insets(20, 16, 0, 16));
                progressStepsBox.getChildren().add(connector);
            }
        }
    }

    private int getCurrentStepIndex(String step) {
        switch (step) {
            case "select":
                return 0;
            case "configure":
                return 1;
            case "connect":
                return 2;
            case "complete":
                return 3;
            default:
                return 0;
        }
    }

    private void showSelectTypeStep() {
        stepContentContainer.getChildren().clear();

        Label title = new Label("Choose Device Type");
        title.getStyleClass().add("step-title");

        GridPane deviceGrid = new GridPane();
        deviceGrid.getStyleClass().add("device-type-grid");
        deviceGrid.setHgap(16);
        deviceGrid.setVgap(16);
        VBox.setMargin(deviceGrid, new Insets(16, 0, 0, 0));

        // Device types
        String[][] devices = {
                { "camera", "Security Camera", "Add a new camera for live monitoring", "blue", "CAMERA" },
                { "door", "Door Sensor", "Monitor door open/close status", "green", "LOCK" },
                { "window", "Window Sensor", "Track window security", "amber", "TH" },
                { "motion", "Motion Detector", "Detect movement in areas", "purple", "FEED" }
        };

        int col = 0;
        int row = 0;
        for (String[] device : devices) {
            VBox card = createDeviceTypeCard(device[0], device[1], device[2], device[3], device[4]);
            deviceGrid.add(card, col, row);
            GridPane.setHgrow(card, Priority.ALWAYS);
            col++;
            if (col > 1) {
                col = 0;
                row++;
            }
        }

        stepContentContainer.getChildren().addAll(title, deviceGrid);
    }

    private VBox createDeviceTypeCard(String type, String name, String description, String color, String iconName) {
        VBox card = new VBox();
        card.getStyleClass().add("device-type-card");
        card.setPadding(new Insets(24));
        card.setSpacing(16);
        card.setCursor(javafx.scene.Cursor.HAND);

        HBox content = new HBox();
        content.setSpacing(16);
        content.setAlignment(Pos.TOP_LEFT);

        // Icon
        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().addAll("device-type-icon-box", "device-type-icon-" + color);
        iconBox.setPadding(new Insets(16));

        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName(iconName);
        icon.setSize("32");
        icon.getStyleClass().add("device-type-icon");
        iconBox.getChildren().add(icon);

        // Text
        VBox textBox = new VBox();
        textBox.setSpacing(4);
        HBox.setHgrow(textBox, Priority.ALWAYS);

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("device-type-name");

        Label descLabel = new Label(description);
        descLabel.getStyleClass().add("device-type-description");
        descLabel.setWrapText(true);

        textBox.getChildren().addAll(nameLabel, descLabel);
        content.getChildren().addAll(iconBox, textBox);
        card.getChildren().add(content);

        // Click handler
        card.setOnMouseClicked(e -> {
            selectedDeviceType = type;
            selectedDeviceName = name;
            currentStep = "configure";
            buildProgressSteps();
            showConfigureStep();
        });

        return card;
    }

    private void showConfigureStep() {
        stepContentContainer.getChildren().clear();

        Label title = new Label("Configure Device");
        title.getStyleClass().add("step-title");

        VBox formCard = new VBox();
        formCard.getStyleClass().add("configure-form-card");
        formCard.setPadding(new Insets(24));
        formCard.setSpacing(16);
        formCard.setMaxWidth(600);

        // Device Name
        VBox nameField = new VBox();
        nameField.setSpacing(8);
        Label nameLabel = new Label("Device Name");
        nameLabel.getStyleClass().add("form-field-label");
        TextField nameInput = new TextField();
        nameInput.setPromptText("e.g., Front Door Camera");
        nameInput.getStyleClass().add("form-text-field");
        nameField.getChildren().addAll(nameLabel, nameInput);

        // Location
        VBox locationField = new VBox();
        locationField.setSpacing(8);
        Label locationLabel = new Label("Location");
        locationLabel.getStyleClass().add("form-field-label");
        ComboBox<String> locationCombo = new ComboBox<>();
        locationCombo.getItems().addAll("Entrance", "Living Room", "Kitchen", "Bedroom", "Garage", "Backyard");
        locationCombo.setPromptText("Select location");
        locationCombo.getStyleClass().add("form-combo-box");
        locationCombo.setMaxWidth(Double.MAX_VALUE);
        locationField.getChildren().addAll(locationLabel, locationCombo);

        // Security Zone
        VBox zoneField = new VBox();
        zoneField.setSpacing(8);
        Label zoneLabel = new Label("Security Zone");
        zoneLabel.getStyleClass().add("form-field-label");
        ComboBox<String> zoneCombo = new ComboBox<>();
        zoneCombo.getItems().addAll("Perimeter", "Interior", "Entry Points");
        zoneCombo.setPromptText("Select zone");
        zoneCombo.getStyleClass().add("form-combo-box");
        zoneCombo.setMaxWidth(Double.MAX_VALUE);
        zoneField.getChildren().addAll(zoneLabel, zoneCombo);

        // Buttons
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(12);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(buttonBox, new Insets(8, 0, 0, 0));

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("secondary-btn");
        backBtn.setOnAction(e -> {
            currentStep = "select";
            buildProgressSteps();
            showSelectTypeStep();
        });

        Button continueBtn = new Button("Continue");
        continueBtn.getStyleClass().add("primary-btn");
        continueBtn.setOnAction(e -> {
            // Store form data
            deviceName = nameInput.getText().trim();
            deviceLocation = locationCombo.getValue();
            deviceZone = zoneCombo.getValue();

            // Validate
            if (deviceName.isEmpty()) {
                showAlert("Please enter a device name");
                return;
            }
            if (deviceLocation == null || deviceLocation.isEmpty()) {
                showAlert("Please select a location");
                return;
            }

            currentStep = "connect";
            buildProgressSteps();
            showConnectStep();
        });

        buttonBox.getChildren().addAll(backBtn, continueBtn);

        formCard.getChildren().addAll(nameField, locationField, zoneField, buttonBox);
        stepContentContainer.getChildren().addAll(title, formCard);
    }

    private void showConnectStep() {
        stepContentContainer.getChildren().clear();

        Label title = new Label("Connect Device");
        title.getStyleClass().add("step-title");

        VBox connectCard = new VBox();
        connectCard.getStyleClass().add("connect-card");
        connectCard.setPadding(new Insets(48));
        connectCard.setSpacing(24);
        connectCard.setAlignment(Pos.CENTER);
        connectCard.setMaxWidth(600);

        // WiFi Icon
        StackPane iconCircle = new StackPane();
        iconCircle.getStyleClass().add("connect-icon-circle");
        iconCircle.setPadding(new Insets(32));

        FontAwesomeIconView wifiIcon = new FontAwesomeIconView();
        wifiIcon.setGlyphName("WIFI");
        wifiIcon.setSize("64");
        wifiIcon.getStyleClass().add("connect-wifi-icon");
        iconCircle.getChildren().add(wifiIcon);

        // Text
        Label searchingLabel = new Label("Searching for Device...");
        searchingLabel.getStyleClass().add("connect-title");

        Label instructionLabel = new Label("Make sure your device is powered on and in pairing mode");
        instructionLabel.getStyleClass().add("connect-subtitle");
        instructionLabel.setWrapText(true);
        instructionLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        instructionLabel.setMaxWidth(400);

        // Status items
        VBox statusBox = new VBox();
        statusBox.setSpacing(12);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        statusBox.setMaxWidth(400);

        HBox status1 = createStatusItem("Device powered on", true);
        HBox status2 = createStatusItem("WiFi network detected", true);
        HBox status3 = createStatusItem("Connecting to device...", false);

        statusBox.getChildren().addAll(status1, status2, status3);

        // Buttons
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(12);
        buttonBox.setAlignment(Pos.CENTER);

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("secondary-btn");
        backBtn.setOnAction(e -> {
            currentStep = "configure";
            buildProgressSteps();
            showConfigureStep();
        });

        Button skipBtn = new Button("Skip for Now");
        skipBtn.getStyleClass().add("primary-btn");
        skipBtn.setOnAction(e -> {
            // Save device to database
            saveDeviceToDatabase();

            currentStep = "complete";
            buildProgressSteps();
            showCompleteStep();
        });

        buttonBox.getChildren().addAll(backBtn, skipBtn);

        connectCard.getChildren().addAll(iconCircle, searchingLabel, instructionLabel, statusBox, buttonBox);
        stepContentContainer.getChildren().addAll(title, connectCard);
    }

    private HBox createStatusItem(String text, boolean completed) {
        HBox item = new HBox();
        item.setSpacing(12);
        item.setAlignment(Pos.CENTER_LEFT);

        if (completed) {
            FontAwesomeIconView checkIcon = new FontAwesomeIconView();
            checkIcon.setGlyphName("CHECK_CIRCLE");
            checkIcon.setSize("20");
            checkIcon.getStyleClass().add("status-icon-completed");
            item.getChildren().add(checkIcon);
        } else {
            ProgressIndicator spinner = new ProgressIndicator();
            spinner.getStyleClass().add("status-spinner");
            spinner.setPrefSize(20, 20);
            item.getChildren().add(spinner);
        }

        Label label = new Label(text);
        label.getStyleClass().add(completed ? "status-text-completed" : "status-text-pending");
        item.getChildren().add(label);

        return item;
    }

    private void showCompleteStep() {
        stepContentContainer.getChildren().clear();

        VBox completeCard = new VBox();
        completeCard.getStyleClass().add("complete-card");
        completeCard.setPadding(new Insets(48));
        completeCard.setSpacing(24);
        completeCard.setAlignment(Pos.CENTER);
        completeCard.setMaxWidth(600);

        // Success Icon
        StackPane iconCircle = new StackPane();
        iconCircle.getStyleClass().add("complete-icon-circle");
        iconCircle.setPadding(new Insets(32));

        FontAwesomeIconView successIcon = new FontAwesomeIconView();
        successIcon.setGlyphName("CHECK_CIRCLE");
        successIcon.setSize("64");
        successIcon.getStyleClass().add("complete-success-icon");
        iconCircle.getChildren().add(successIcon);

        // Text
        Label successTitle = new Label("Device Added Successfully!");
        successTitle.getStyleClass().add("complete-title");

        Label successSubtitle = new Label("Your new device is now connected and ready to use");
        successSubtitle.getStyleClass().add("complete-subtitle");
        successSubtitle.setWrapText(true);
        successSubtitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        successSubtitle.setMaxWidth(400);

        // Buttons
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(12);
        buttonBox.setAlignment(Pos.CENTER);

        Button devicesBtn = new Button("Back to Devices");
        devicesBtn.getStyleClass().add("secondary-btn");
        devicesBtn.setOnAction(e -> handleBack());

        Button anotherBtn = new Button("Add Another Device");
        anotherBtn.getStyleClass().add("primary-btn");
        anotherBtn.setOnAction(e -> {
            currentStep = "select";
            selectedDeviceType = "";
            selectedDeviceName = "";
            buildProgressSteps();
            showSelectTypeStep();
        });

        buttonBox.getChildren().addAll(devicesBtn, anotherBtn);

        completeCard.getChildren().addAll(iconCircle, successTitle, successSubtitle, buttonBox);
        stepContentContainer.getChildren().add(completeCard);
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/devices.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) stepContentContainer.getScene().getWindow();
            Scene scene = new Scene(root, stage.getScene().getWidth(), stage.getScene().getHeight());
            scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveDeviceToDatabase() {
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    int homeId = context.getCurrentHome().getHomeId();

                    if (selectedDeviceType.equals("camera")) {
                        // Create Camera
                        Camera camera = new Camera();
                        camera.setHomeId(homeId);
                        camera.setZoneId(null); // Optional zone mapping can be added later
                        camera.setDeviceType(DeviceType.CAMERA);
                        camera.setName(deviceName);
                        camera.setModel("Generic Model"); // Default model
                        camera.setStatus(DeviceStatus.ONLINE);
                        camera.setLocation(deviceLocation);
                        camera.setResolution("1080p"); // Default resolution
                        camera.setRecordingMode("Continuous"); // Default recording mode

                        CameraDAO cameraDAO = context.getCameraDAO();
                        Camera saved = cameraDAO.create(camera);
                        return saved != null;

                    } else {
                        // Create Sensor (for door, window, motion)
                        Sensor sensor = new Sensor();
                        sensor.setHomeId(homeId);
                        sensor.setZoneId(null);

                        // Map sensor type name
                        String sensorTypeName;
                        switch (selectedDeviceType) {
                            case "door":
                                sensorTypeName = "Door";
                                break;
                            case "window":
                                sensorTypeName = "Window";
                                break;
                            case "motion":
                                sensorTypeName = "Motion";
                                break;
                            default:
                                sensorTypeName = "Motion";
                        }

                        sensor.setDeviceType(DeviceType.SENSOR);
                        sensor.setName(deviceName);
                        sensor.setModel("Generic Model");
                        sensor.setStatus(DeviceStatus.ONLINE);
                        sensor.setLocation(deviceLocation);
                        sensor.setSensorType(sensorTypeName);
                        sensor.setSensitivity(50); // Default sensitivity
                        sensor.setThreshold(0.0f); // Default threshold

                        SensorDAO sensorDAO = context.getSensorDAO();
                        Sensor saved = sensorDAO.create(sensor);
                        return saved != null;
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            Boolean success = task.getValue();
            if (!success) {
                Platform.runLater(() -> showAlert("Failed to save device to database"));
            }
        });

        task.setOnFailed(e -> {
            Platform.runLater(() -> showAlert("Error saving device: " + task.getException().getMessage()));
        });

        new Thread(task).start();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Required");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
