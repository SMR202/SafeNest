package com.example.controller;

import com.example.mappers.ScheduleMapper;
import com.example.model.Schedule;
import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.ScheduleDAO;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SchedulesController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    // Stats Labels
    @FXML
    private Label totalSchedulesLabel;
    @FXML
    private Label activeSchedulesLabel;
    @FXML
    private Label nextEventLabel;

    // Schedules Container
    @FXML
    private VBox schedulesContainer;

    private List<Schedule> schedules = new ArrayList<>();
    private Map<Schedule, Integer> scheduleIdMap = new HashMap<>(); // Track backend schedule IDs

    @FXML
    public void initialize() {
        System.out.println("Schedules initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("schedules");
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Load schedules from database
        loadSchedulesFromDatabase();
    }

    private void loadSchedulesFromDatabase() {
        Task<List<Schedule>> task = new Task<>() {
            @Override
            protected List<Schedule> call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    ScheduleDAO scheduleDAO = context.getScheduleDAO();
                    int homeId = context.getCurrentHome().getHomeId();

                    List<com.safenest.model.Schedule> backendSchedules = scheduleDAO.findByHomeId(homeId);
                    List<Schedule> frontendSchedules = new ArrayList<>();
                    scheduleIdMap.clear();

                    for (com.safenest.model.Schedule backendSchedule : backendSchedules) {
                        Schedule frontendSchedule = ScheduleMapper.toFrontendSchedule(backendSchedule);
                        if (frontendSchedule != null) {
                            frontendSchedules.add(frontendSchedule);
                            scheduleIdMap.put(frontendSchedule, backendSchedule.getScheduleId());
                        }
                    }

                    return frontendSchedules;

                } catch (Exception e) {
                    e.printStackTrace();
                    return new ArrayList<>();
                }
            }
        };

        task.setOnSucceeded(e -> {
            schedules = task.getValue();
            updateStats();
            populateSchedules();
        });

        task.setOnFailed(e -> {
            System.err.println("Failed to load schedules: " + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void updateStats() {
        totalSchedulesLabel.setText(String.valueOf(schedules.size()));

        long activeCount = schedules.stream().filter(Schedule::isEnabled).count();
        activeSchedulesLabel.setText(String.valueOf(activeCount));

        // Find next event (earliest time among enabled schedules)
        String nextEvent = schedules.stream()
                .filter(Schedule::isEnabled)
                .map(Schedule::getTime)
                .sorted()
                .findFirst()
                .orElse("N/A");
        nextEventLabel.setText(nextEvent);
    }

    private void populateSchedules() {
        schedulesContainer.getChildren().clear();

        for (Schedule schedule : schedules) {
            schedulesContainer.getChildren().add(createScheduleCard(schedule));
        }
    }

    private VBox createScheduleCard(Schedule schedule) {
        VBox card = new VBox();
        card.getStyleClass().add("schedule-card");

        HBox content = new HBox();
        content.setSpacing(16);
        content.setPadding(new Insets(24));
        content.setAlignment(Pos.TOP_LEFT);

        // Icon
        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().add("schedule-icon-box");
        if (schedule.isEnabled()) {
            iconBox.getStyleClass().add("schedule-icon-enabled");
        } else {
            iconBox.getStyleClass().add("schedule-icon-disabled");
        }
        iconBox.setAlignment(Pos.CENTER);

        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName("CLOCK_ALT");
        icon.setSize("24");
        icon.getStyleClass().add("schedule-icon");
        if (!schedule.isEnabled()) {
            icon.getStyleClass().add("schedule-icon-inactive");
        }
        iconBox.getChildren().add(icon);

        // Content
        VBox contentBox = new VBox();
        contentBox.setSpacing(12);
        HBox.setHgrow(contentBox, Priority.ALWAYS);

        // Header Row
        HBox headerRow = new HBox();
        headerRow.setSpacing(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox();
        titleBox.setSpacing(8);
        HBox.setHgrow(titleBox, Priority.ALWAYS);

        HBox titleLine = new HBox();
        titleLine.setSpacing(12);
        titleLine.setAlignment(Pos.CENTER_LEFT);

        Label nameLabel = new Label(schedule.getName());
        nameLabel.getStyleClass().add("schedule-name");

        if (schedule.isEnabled()) {
            Label activeBadge = new Label("Active");
            activeBadge.getStyleClass().addAll("schedule-badge", "schedule-badge-active");
            titleLine.getChildren().addAll(nameLabel, activeBadge);
        } else {
            titleLine.getChildren().add(nameLabel);
        }

        Label descLabel = new Label(schedule.getDescription());
        descLabel.getStyleClass().add("schedule-description");

        titleBox.getChildren().addAll(titleLine, descLabel);

        Button menuBtn = new Button();
        menuBtn.getStyleClass().add("schedule-menu-btn");
        FontAwesomeIconView menuIcon = new FontAwesomeIconView();
        menuIcon.setGlyphName("ELLIPSIS_V");
        menuIcon.setSize("14");
        menuBtn.setGraphic(menuIcon);

        headerRow.getChildren().addAll(titleBox, menuBtn);

        // Time and Days Row
        HBox detailsRow = new HBox();
        detailsRow.setSpacing(24);
        detailsRow.setAlignment(Pos.CENTER_LEFT);

        // Time
        HBox timeBox = new HBox();
        timeBox.setSpacing(8);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        FontAwesomeIconView timeIcon = new FontAwesomeIconView();
        timeIcon.setGlyphName("CLOCK_ALT");
        timeIcon.setSize("14");
        timeIcon.getStyleClass().add("schedule-detail-icon");

        Label timeLabel = new Label(schedule.getTime());
        timeLabel.getStyleClass().add("schedule-time");

        timeBox.getChildren().addAll(timeIcon, timeLabel);

        // Days
        HBox daysBox = new HBox();
        daysBox.setSpacing(8);
        daysBox.setAlignment(Pos.CENTER_LEFT);

        FontAwesomeIconView calendarIcon = new FontAwesomeIconView();
        calendarIcon.setGlyphName("CALENDAR");
        calendarIcon.setSize("14");
        calendarIcon.getStyleClass().add("schedule-detail-icon");

        HBox daysBadgesBox = new HBox();
        daysBadgesBox.setSpacing(4);
        daysBadgesBox.setAlignment(Pos.CENTER_LEFT);

        for (String day : schedule.getDays()) {
            Label dayBadge = new Label(day);
            dayBadge.getStyleClass().addAll("schedule-day-badge");
            daysBadgesBox.getChildren().add(dayBadge);
        }

        daysBox.getChildren().addAll(calendarIcon, daysBadgesBox);

        detailsRow.getChildren().addAll(timeBox, daysBox);

        // Footer Row (Action and Toggle)
        HBox footerRow = new HBox();
        footerRow.setSpacing(16);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        footerRow.setPadding(new Insets(16, 0, 0, 0));
        footerRow.getStyleClass().add("schedule-footer");

        Label actionBadge = new Label(schedule.getAction());
        actionBadge.getStyleClass().addAll("schedule-action-badge");

        // Toggle with label
        HBox toggleBox = new HBox();
        toggleBox.setSpacing(12);
        toggleBox.setAlignment(Pos.CENTER_RIGHT);

        Label toggleLabel = new Label(schedule.isEnabled() ? "Enabled" : "Disabled");
        toggleLabel.getStyleClass().add("schedule-toggle-label");

        ToggleButton toggle = new ToggleButton();
        toggle.setSelected(schedule.isEnabled());
        toggle.getStyleClass().add("device-toggle-switch");
        toggle.setMaxWidth(44);
        toggle.setMinWidth(44);
        toggle.setPrefWidth(44);
        toggle.setMaxHeight(24);
        toggle.setMinHeight(24);
        toggle.setPrefHeight(24);
        toggle.setOnAction(e -> {
            boolean newEnabledState = toggle.isSelected();
            schedule.setEnabled(newEnabledState);
            toggleLabel.setText(schedule.isEnabled() ? "Enabled" : "Disabled");
            updateStats();

            // Persist to database
            updateScheduleInDatabase(schedule);

            // Refresh UI to show icon changes
            populateSchedules();
        });

        toggleBox.getChildren().addAll(toggleLabel, toggle);

        footerRow.getChildren().addAll(actionBadge, toggleBox);

        contentBox.getChildren().addAll(headerRow, detailsRow, footerRow);
        content.getChildren().addAll(iconBox, contentBox);
        card.getChildren().add(content);

        return card;
    }

    private void updateScheduleInDatabase(Schedule schedule) {
        Integer scheduleId = scheduleIdMap.get(schedule);
        if (scheduleId == null)
            return;

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    ScheduleDAO scheduleDAO = context.getScheduleDAO();
                    int homeId = context.getCurrentHome().getHomeId();

                    // Convert frontend to backend
                    com.safenest.model.Schedule backendSchedule = ScheduleMapper.toBackendSchedule(schedule, homeId);
                    backendSchedule.setScheduleId(scheduleId);

                    return scheduleDAO.update(backendSchedule);

                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                System.out.println("Schedule updated: " + schedule.getName() + " - " +
                        (schedule.isEnabled() ? "enabled" : "disabled"));
            } else {
                System.err.println("Failed to update schedule: " + schedule.getName());
            }
        });

        task.setOnFailed(e -> {
            System.err.println("Error updating schedule: " + task.getException().getMessage());
        });

        new Thread(task).start();
    }

    @FXML
    private void handleCreateSchedule() {
        showCreateScheduleDialog();
    }

    private void showCreateScheduleDialog() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Create New Schedule");

        // Main container
        VBox root = new VBox();
        root.getStyleClass().add("dialog-container");
        root.setPadding(new Insets(24));
        root.setSpacing(20);
        root.setStyle("-fx-background-color: #f8f9fa;");

        // Title
        Label titleLabel = new Label("Create New Schedule");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1a1a1a;");

        // Form container
        VBox formContainer = new VBox();
        formContainer.setSpacing(16);
        formContainer.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-padding: 24;");

        // Schedule Name
        VBox nameField = createFormField("Schedule Name", "e.g., Morning Disarm");
        TextField nameInput = (TextField) ((VBox) nameField.getChildren().get(1)).getChildren().get(0);

        // Description
        VBox descField = createFormField("Description", "Brief description of this schedule");
        TextField descInput = (TextField) ((VBox) descField.getChildren().get(1)).getChildren().get(0);

        // Action Selection
        Label actionLabel = new Label("Action");
        actionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #374151;");

        HBox actionBox = new HBox();
        actionBox.setSpacing(12);

        ToggleGroup actionGroup = new ToggleGroup();

        RadioButton armRadio = new RadioButton("Arm System");
        armRadio.setToggleGroup(actionGroup);
        armRadio.setSelected(true);
        armRadio.setStyle("-fx-font-size: 14px;");

        RadioButton disarmRadio = new RadioButton("Disarm System");
        disarmRadio.setToggleGroup(actionGroup);
        disarmRadio.setStyle("-fx-font-size: 14px;");

        actionBox.getChildren().addAll(armRadio, disarmRadio);

        VBox actionField = new VBox(8);
        actionField.getChildren().addAll(actionLabel, actionBox);

        // Time Selection
        Label timeLabel = new Label("Time");
        timeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #374151;");

        HBox timeBox = new HBox();
        timeBox.setSpacing(8);

        ComboBox<String> hourCombo = new ComboBox<>();
        for (int i = 1; i <= 12; i++) {
            hourCombo.getItems().add(String.format("%02d", i));
        }
        hourCombo.setValue("07");
        hourCombo.setPrefWidth(80);

        Label colonLabel = new Label(":");
        colonLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> minuteCombo = new ComboBox<>();
        minuteCombo.getItems().addAll("00", "15", "30", "45");
        minuteCombo.setValue("00");
        minuteCombo.setPrefWidth(80);

        ComboBox<String> ampmCombo = new ComboBox<>();
        ampmCombo.getItems().addAll("AM", "PM");
        ampmCombo.setValue("AM");
        ampmCombo.setPrefWidth(80);

        timeBox.getChildren().addAll(hourCombo, colonLabel, minuteCombo, ampmCombo);

        VBox timeField = new VBox(8);
        timeField.getChildren().addAll(timeLabel, timeBox);

        // Days Selection
        Label daysLabel = new Label("Repeat On");
        daysLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #374151;");

        HBox daysBox = new HBox();
        daysBox.setSpacing(8);

        String[] dayNames = { "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun" };
        List<CheckBox> dayCheckBoxes = new ArrayList<>();

        for (String day : dayNames) {
            CheckBox dayCheck = new CheckBox(day);
            dayCheck.setSelected(true);
            dayCheck.setStyle("-fx-font-size: 13px;");
            dayCheckBoxes.add(dayCheck);
            daysBox.getChildren().add(dayCheck);
        }

        VBox daysField = new VBox(8);
        daysField.getChildren().addAll(daysLabel, daysBox);

        // Add all fields to form
        formContainer.getChildren().addAll(nameField, descField, actionField, timeField, daysField);

        // Buttons
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(12);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("secondary-btn");
        cancelBtn.setPrefWidth(100);
        cancelBtn.setOnAction(e -> dialog.close());

        Button createBtn = new Button("Create");
        createBtn.getStyleClass().add("primary-btn");
        createBtn.setPrefWidth(100);
        createBtn.setOnAction(e -> {
            String name = nameInput.getText().trim();
            String description = descInput.getText().trim();

            if (name.isEmpty()) {
                showAlert("Please enter a schedule name");
                return;
            }

            String action = armRadio.isSelected() ? "ARM" : "DISARM";
            String time = hourCombo.getValue() + ":" + minuteCombo.getValue() + " " + ampmCombo.getValue();

            List<String> selectedDays = dayCheckBoxes.stream()
                    .filter(CheckBox::isSelected)
                    .map(CheckBox::getText)
                    .collect(Collectors.toList());

            if (selectedDays.isEmpty()) {
                showAlert("Please select at least one day");
                return;
            }

            // Create schedule
            createScheduleInDatabase(name, description, action, time, selectedDays);
            dialog.close();
        });

        buttonBox.getChildren().addAll(cancelBtn, createBtn);

        // Add everything to root
        root.getChildren().addAll(titleLabel, formContainer, buttonBox);

        // Create scene and show
        Scene scene = new Scene(root, 500, 600);
        scene.getStylesheets().add(getClass().getResource("/com/example/styles.css").toExternalForm());
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private VBox createFormField(String label, String placeholder) {
        VBox field = new VBox();
        field.setSpacing(8);

        Label fieldLabel = new Label(label);
        fieldLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #374151;");

        VBox inputContainer = new VBox();
        TextField input = new TextField();
        input.setPromptText(placeholder);
        input.setStyle("-fx-font-size: 14px; -fx-padding: 10; -fx-background-radius: 6; -fx-border-radius: 6;");
        input.setPrefHeight(40);
        inputContainer.getChildren().add(input);

        field.getChildren().addAll(fieldLabel, inputContainer);
        return field;
    }

    private void createScheduleInDatabase(String name, String description, String action,
            String time, List<String> days) {
        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    ScheduleDAO scheduleDAO = context.getScheduleDAO();
                    int homeId = context.getCurrentHome().getHomeId();

                    // Create frontend schedule first
                    String tempId = "new";
                    Schedule frontendSchedule = new Schedule(tempId, name, description, time,
                            days, action, true);

                    // Convert to backend
                    com.safenest.model.Schedule backendSchedule = ScheduleMapper.toBackendSchedule(frontendSchedule,
                            homeId);

                    // Save to database
                    com.safenest.model.Schedule saved = scheduleDAO.create(backendSchedule);

                    return saved != null;

                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                System.out.println("Schedule created successfully");
                // Reload schedules
                loadSchedulesFromDatabase();
            } else {
                showAlert("Failed to create schedule");
            }
        });

        task.setOnFailed(e -> {
            showAlert("Error creating schedule: " + task.getException().getMessage());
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
