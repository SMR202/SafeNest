package com.example.controller;

import com.example.mappers.HistoryEventMapper;
import com.example.model.HistoryEvent;
import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.DeviceDAO;
import com.safenest.dao.EventDAO;
import com.safenest.model.Device;
import com.safenest.model.Event;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HistoryController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    // Stats Labels
    @FXML
    private Label totalEventsLabel;
    @FXML
    private Label todayEventsLabel;
    @FXML
    private Label weekEventsLabel;
    @FXML
    private Label highPriorityLabel;

    // Date Pickers
    @FXML
    private DatePicker startDatePicker;
    @FXML
    private DatePicker endDatePicker;

    // Timeline Container
    @FXML
    private VBox timelineContainer;

    private List<HistoryEvent> historyEvents = new ArrayList<>();

    @FXML
    public void initialize() {
        System.out.println("History initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("history");
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Load events from database
        loadHistoryFromDatabase();
    }

    private void loadHistoryFromDatabase() {
        Task<List<HistoryEvent>> task = new Task<>() {
            @Override
            protected List<HistoryEvent> call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    EventDAO eventDAO = context.getEventDAO();
                    DeviceDAO deviceDAO = context.getDeviceDAO();

                    List<Event> backendEvents = eventDAO.findAll();
                    List<HistoryEvent> frontendEvents = new ArrayList<>();

                    for (Event event : backendEvents) {
                        // Get device details
                        Device device = deviceDAO.findById(event.getDeviceId());
                        String deviceName = device != null ? device.getName() : "Unknown Device";
                        String location = device != null ? device.getLocation() : "Unknown";

                        // Convert to frontend model
                        // Note: We don't have user info in Events table, so we default to "System"
                        HistoryEvent frontendEvent = HistoryEventMapper.toFrontendHistoryEvent(
                                event, "System", deviceName, location);

                        if (frontendEvent != null) {
                            frontendEvents.add(frontendEvent);
                        }
                    }

                    // Sort by timestamp descending (newest first)
                    frontendEvents.sort((e1, e2) -> e2.getTimestamp().compareTo(e1.getTimestamp()));

                    return frontendEvents;

                } catch (Exception e) {
                    e.printStackTrace();
                    return new ArrayList<>();
                }
            }
        };

        task.setOnSucceeded(e -> {
            historyEvents = task.getValue();
            updateStats();
            populateTimeline();
        });

        task.setOnFailed(e -> {
            System.err.println("Failed to load history: " + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void updateStats() {
        totalEventsLabel.setText(String.valueOf(historyEvents.size()));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfDay = now.truncatedTo(ChronoUnit.DAYS);
        LocalDateTime weekAgo = now.minusDays(7);

        long todayCount = historyEvents.stream()
                .filter(e -> e.getTimestamp().isAfter(startOfDay))
                .count();
        todayEventsLabel.setText(String.valueOf(todayCount));

        long weekCount = historyEvents.stream()
                .filter(e -> e.getTimestamp().isAfter(weekAgo))
                .count();
        weekEventsLabel.setText(String.valueOf(weekCount));

        long highPriorityCount = historyEvents.stream()
                .filter(e -> "high".equals(e.getSeverity()))
                .count();
        highPriorityLabel.setText(String.valueOf(highPriorityCount));
    }

    private void populateTimeline() {
        timelineContainer.getChildren().clear();

        // Group events by date
        Map<String, List<HistoryEvent>> groupedEvents = new LinkedHashMap<>();
        for (HistoryEvent event : historyEvents) {
            String dateKey = formatDateGroup(event.getTimestamp());
            groupedEvents.computeIfAbsent(dateKey, k -> new ArrayList<>()).add(event);
        }

        // Create timeline sections
        for (Map.Entry<String, List<HistoryEvent>> entry : groupedEvents.entrySet()) {
            VBox section = createTimelineSection(entry.getKey(), entry.getValue());
            timelineContainer.getChildren().add(section);
        }
    }

    private VBox createTimelineSection(String dateLabel, List<HistoryEvent> events) {
        VBox section = new VBox();
        section.setSpacing(12);

        // Date Header
        HBox headerRow = new HBox();
        headerRow.setSpacing(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label dateHeaderLabel = new Label(dateLabel);
        dateHeaderLabel.getStyleClass().add("timeline-date-header");

        Region separator = new Region();
        HBox.setHgrow(separator, Priority.ALWAYS);
        separator.getStyleClass().add("timeline-separator");

        headerRow.getChildren().addAll(dateHeaderLabel, separator);

        // Events
        VBox eventsBox = new VBox();
        eventsBox.setSpacing(12);

        for (HistoryEvent event : events) {
            eventsBox.getChildren().add(createEventCard(event));
        }

        section.getChildren().addAll(headerRow, eventsBox);
        return section;
    }

    private VBox createEventCard(HistoryEvent event) {
        VBox card = new VBox();
        card.getStyleClass().add("history-event-card");
        card.setPadding(new Insets(16));

        HBox content = new HBox();
        content.setSpacing(16);
        content.setAlignment(Pos.TOP_LEFT);

        // Icon
        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().add("history-icon-box");
        iconBox.getStyleClass().add(getIconStyleClass(event.getSeverity()));
        iconBox.setPadding(new Insets(8));

        Label iconEmoji = new Label(getEventIcon(event.getType()));
        iconEmoji.getStyleClass().add("history-icon-emoji");
        iconBox.getChildren().add(iconEmoji);

        // Content
        VBox contentBox = new VBox();
        contentBox.setSpacing(8);
        HBox.setHgrow(contentBox, Priority.ALWAYS);

        // Top Row - Message and Severity Badge
        HBox topRow = new HBox();
        topRow.setSpacing(8);
        topRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(topRow, Priority.ALWAYS);

        VBox messageBox = new VBox();
        messageBox.setSpacing(4);
        HBox.setHgrow(messageBox, Priority.ALWAYS);

        HBox titleRow = new HBox();
        titleRow.setSpacing(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label messageLabel = new Label(event.getMessage());
        messageLabel.getStyleClass().add("history-event-message");

        Label typeBadge = new Label(event.getType());
        typeBadge.getStyleClass().addAll("history-type-badge");

        titleRow.getChildren().addAll(messageLabel, typeBadge);

        Label locationLabel = new Label(event.getLocation() + " • " + formatTime(event.getTimestamp()));
        locationLabel.getStyleClass().add("history-event-location");

        messageBox.getChildren().addAll(titleRow, locationLabel);

        Label severityBadge = new Label(event.getSeverity());
        severityBadge.getStyleClass().addAll("history-severity-badge",
                "severity-" + event.getSeverity());

        topRow.getChildren().addAll(messageBox, severityBadge);

        // User and Device Info
        HBox infoRow = new HBox();
        infoRow.setSpacing(16);
        infoRow.setAlignment(Pos.CENTER_LEFT);
        infoRow.getStyleClass().add("history-info-row");

        if (event.getUser() != null) {
            Label userInfo = new Label("User: ");
            userInfo.getStyleClass().add("history-info-label");
            Label userName = new Label(event.getUser());
            userName.getStyleClass().add("history-info-value");
            HBox userBox = new HBox(userInfo, userName);
            userBox.setSpacing(4);
            infoRow.getChildren().add(userBox);
        }

        if (event.getDevice() != null) {
            Label deviceInfo = new Label("Device: ");
            deviceInfo.getStyleClass().add("history-info-label");
            Label deviceName = new Label(event.getDevice());
            deviceName.getStyleClass().add("history-info-value");
            HBox deviceBox = new HBox(deviceInfo, deviceName);
            deviceBox.setSpacing(4);
            infoRow.getChildren().add(deviceBox);
        }

        contentBox.getChildren().addAll(topRow, infoRow);
        content.getChildren().addAll(iconBox, contentBox);
        card.getChildren().add(content);

        return card;
    }

    private String formatDateGroup(LocalDateTime timestamp) {
        LocalDateTime now = LocalDateTime.now();
        long daysDiff = ChronoUnit.DAYS.between(timestamp.toLocalDate(), now.toLocalDate());

        if (daysDiff == 0) {
            return "Today";
        } else if (daysDiff == 1) {
            return "Yesterday";
        } else if (daysDiff < 7) {
            return daysDiff + " days ago";
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, yyyy");
            return timestamp.format(formatter);
        }
    }

    private String formatTime(LocalDateTime timestamp) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("h:mm a");
        return timestamp.format(formatter);
    }

    private String getEventIcon(String type) {
        switch (type) {
            case "motion":
                return "🔔";
            case "door":
                return "🔔";
            case "window":
                return "🔔";
            case "camera":
                return "🔔";
            default:
                return "🔔";
        }
    }

    private String getIconStyleClass(String severity) {
        switch (severity) {
            case "high":
                return "history-icon-high";
            case "medium":
                return "history-icon-medium";
            default:
                return "history-icon-low";
        }
    }

    @FXML
    private void handleApplyDateFilter() {
        System.out.println("Apply date filter clicked");
    }
}
