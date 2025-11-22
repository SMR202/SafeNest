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
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Button;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        System.out.println("Create Schedule clicked");
    }
}
