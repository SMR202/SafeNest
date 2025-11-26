package com.example.controller;

import com.example.mappers.HistoryEventMapper;
import com.example.model.HistoryEvent;
import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.DeviceDAO;
import com.safenest.dao.EventDAO;
import com.safenest.model.Device;
import com.safenest.model.Event;
import com.safenest.model.Home;
import com.safenest.model.enums.EventType;
import com.safenest.model.enums.Severity;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    // Filters Panel
    @FXML
    private VBox filtersPanel;
    @FXML
    private ComboBox<String> deviceFilterCombo;
    @FXML
    private ComboBox<String> eventTypeFilterCombo;
    @FXML
    private Button filterBtn;
    @FXML
    private Button exportBtn;

    // Timeline Container
    @FXML
    private VBox timelineContainer;

    private List<HistoryEvent> historyEvents = new ArrayList<>();
    private List<HistoryEvent> filteredEvents = new ArrayList<>();
    private List<Device> allDevices = new ArrayList<>();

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
        applyAllFilters();
    }

    @FXML
    private void handleFilter() {
        // Toggle filters panel visibility
        boolean isVisible = filtersPanel.isVisible();
        filtersPanel.setVisible(!isVisible);
        filtersPanel.setManaged(!isVisible);

        if (!isVisible) {
            // Load devices for filter dropdown
            loadDevicesForFilter();
            // Load event types for filter dropdown
            loadEventTypesForFilter();
        }
    }

    @FXML
    private void handleApplyFilters() {
        applyAllFilters();
    }

    @FXML
    private void handleClearFilters() {
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        deviceFilterCombo.setValue(null);
        eventTypeFilterCombo.setValue(null);
        applyAllFilters();
    }

    @FXML
    private void handleExport() {
        // Show export format dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Export Events");
        alert.setHeaderText("Choose export format");
        alert.setContentText("Select the format you want to export:");

        ButtonType csvButton = new ButtonType("CSV");
        ButtonType pdfButton = new ButtonType("PDF");
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(csvButton, pdfButton, cancelButton);

        alert.showAndWait().ifPresent(type -> {
            if (type == csvButton) {
                exportToCSV();
            } else if (type == pdfButton) {
                exportToPDF();
            }
        });
    }

    private void loadDevicesForFilter() {
        Task<List<Device>> task = new Task<>() {
            @Override
            protected List<Device> call() {
                ApplicationContext ctx = ApplicationContext.getInstance();
                Home currentHome = ctx.getCurrentHome();
                if (currentHome == null) {
                    return new ArrayList<>();
                }
                return ctx.getDeviceDAO().findByHomeId(currentHome.getHomeId());
            }
        };

        task.setOnSucceeded(e -> {
            allDevices = task.getValue();
            deviceFilterCombo.getItems().clear();
            deviceFilterCombo.getItems().add("All Devices");
            for (Device device : allDevices) {
                deviceFilterCombo.getItems().add(device.getName() + " (ID: " + device.getDeviceId() + ")");
            }
            deviceFilterCombo.setValue("All Devices");
        });

        new Thread(task, "load-devices-filter").start();
    }

    private void loadEventTypesForFilter() {
        eventTypeFilterCombo.getItems().clear();
        eventTypeFilterCombo.getItems().add("All Types");
        for (EventType type : EventType.values()) {
            eventTypeFilterCombo.getItems().add(type.name());
        }
        eventTypeFilterCombo.setValue("All Types");
    }

    private void applyAllFilters() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        String deviceFilter = deviceFilterCombo.getValue();
        String eventTypeFilter = eventTypeFilterCombo.getValue();

        Timestamp startTimestamp = null;
        Timestamp endTimestamp = null;
        Integer deviceId = null;
        EventType eventType = null;

        if (startDate != null) {
            startTimestamp = Timestamp.valueOf(startDate.atStartOfDay());
        }
        if (endDate != null) {
            startTimestamp = Timestamp.valueOf(endDate.atTime(23, 59, 59));
        }
        if (deviceFilter != null && !deviceFilter.equals("All Devices") && deviceFilter.contains("(ID: ")) {
            String idStr = deviceFilter.substring(deviceFilter.indexOf("(ID: ") + 5, deviceFilter.indexOf(")"));
            deviceId = Integer.parseInt(idStr);
        }
        if (eventTypeFilter != null && !eventTypeFilter.equals("All Types")) {
            try {
                eventType = EventType.valueOf(eventTypeFilter);
            } catch (IllegalArgumentException ex) {
                // Invalid event type, ignore
            }
        }

        // Load filtered events from database
        loadFilteredEvents(startTimestamp, endTimestamp, deviceId, eventType);
    }

    private void loadFilteredEvents(Timestamp startDate, Timestamp endDate, Integer deviceId, EventType eventType) {
        Task<List<HistoryEvent>> task = new Task<>() {
            @Override
            protected List<HistoryEvent> call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    EventDAO eventDAO = context.getEventDAO();
                    DeviceDAO deviceDAO = context.getDeviceDAO();

                    List<Event> backendEvents = eventDAO.findByFilters(startDate, endDate, deviceId, eventType);
                    List<HistoryEvent> frontendEvents = new ArrayList<>();

                    for (Event event : backendEvents) {
                        Device device = deviceDAO.findById(event.getDeviceId());
                        String deviceName = device != null ? device.getName() : "Unknown Device";
                        String location = device != null ? device.getLocation() : "Unknown";

                        HistoryEvent frontendEvent = HistoryEventMapper.toFrontendHistoryEvent(
                                event, "System", deviceName, location);

                        if (frontendEvent != null) {
                            frontendEvents.add(frontendEvent);
                        }
                    }

                    frontendEvents.sort((e1, e2) -> e2.getTimestamp().compareTo(e1.getTimestamp()));
                    return frontendEvents;

                } catch (Exception e) {
                    e.printStackTrace();
                    return new ArrayList<>();
                }
            }
        };

        task.setOnSucceeded(e -> {
            filteredEvents = task.getValue();
            historyEvents = filteredEvents;
            updateStats();
            populateTimeline();
        });

        task.setOnFailed(e -> {
            System.err.println("Failed to load filtered events: " + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        new Thread(task, "load-filtered-events").start();
    }

    private void exportToCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Events to CSV");
        fileChooser.setInitialFileName("events_export_" + LocalDate.now() + ".csv");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File file = fileChooser.showSaveDialog(exportBtn.getScene().getWindow());
        if (file != null) {
            Task<Boolean> exportTask = new Task<>() {
                @Override
                protected Boolean call() {
                    try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                        // Write header
                        writer.println("Timestamp,Event Type,Device,Location,Severity,Message,User");

                        // Write events (use filtered or all)
                        List<HistoryEvent> eventsToExport = filteredEvents.isEmpty() ? historyEvents : filteredEvents;
                        for (HistoryEvent event : eventsToExport) {
                            writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                                    event.getTimestamp(),
                                    event.getType(),
                                    event.getDevice() != null ? event.getDevice() : "",
                                    event.getLocation() != null ? event.getLocation() : "",
                                    event.getSeverity(),
                                    event.getMessage().replace("\"", "\"\""),
                                    event.getUser() != null ? event.getUser() : "System");
                        }
                        return true;
                    } catch (Exception e) {
                        e.printStackTrace();
                        return false;
                    }
                }
            };

            exportTask.setOnSucceeded(e -> {
                if (Boolean.TRUE.equals(exportTask.getValue())) {
                    // Log export action
                    logExportAction("CSV");

                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("Export Successful");
                    success.setHeaderText("Events exported successfully");
                    success.setContentText("File saved to: " + file.getAbsolutePath());
                    success.showAndWait();
                } else {
                    showExportError();
                }
            });

            exportTask.setOnFailed(e -> showExportError());

            new Thread(exportTask, "export-csv").start();
        }
    }

    private void exportToPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Events to PDF");
        fileChooser.setInitialFileName("events_export_" + LocalDate.now() + ".pdf");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));

        File file = fileChooser.showSaveDialog(exportBtn.getScene().getWindow());
        if (file != null) {
            Task<Boolean> exportTask = new Task<>() {
                @Override
                protected Boolean call() {
                    try (PDDocument document = new PDDocument()) {
                        PDPage page = new PDPage(PDRectangle.A4);
                        document.addPage(page);

                        PDPageContentStream contentStream = new PDPageContentStream(document, page);

                        // Title
                        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
                        contentStream.beginText();
                        contentStream.newLineAtOffset(50, 750);
                        contentStream.showText("SafeNest - Event History Report");
                        contentStream.endText();

                        // Date
                        contentStream.setFont(PDType1Font.HELVETICA, 10);
                        contentStream.beginText();
                        contentStream.newLineAtOffset(50, 730);
                        contentStream.showText("Generated: " + LocalDateTime.now().format(
                                DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a")));
                        contentStream.endText();

                        // Filters applied (if any)
                        float yPosition = 710;
                        if (startDatePicker.getValue() != null || endDatePicker.getValue() != null ||
                                (deviceFilterCombo.getValue() != null
                                        && !deviceFilterCombo.getValue().equals("All Devices"))
                                ||
                                (eventTypeFilterCombo.getValue() != null
                                        && !eventTypeFilterCombo.getValue().equals("All Types"))) {

                            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 11);
                            contentStream.beginText();
                            contentStream.newLineAtOffset(50, yPosition);
                            contentStream.showText("Filters Applied:");
                            contentStream.endText();
                            yPosition -= 15;

                            contentStream.setFont(PDType1Font.HELVETICA, 10);
                            if (startDatePicker.getValue() != null) {
                                contentStream.beginText();
                                contentStream.newLineAtOffset(60, yPosition);
                                contentStream.showText("Start Date: " + startDatePicker.getValue());
                                contentStream.endText();
                                yPosition -= 12;
                            }
                            if (endDatePicker.getValue() != null) {
                                contentStream.beginText();
                                contentStream.newLineAtOffset(60, yPosition);
                                contentStream.showText("End Date: " + endDatePicker.getValue());
                                contentStream.endText();
                                yPosition -= 12;
                            }
                            if (deviceFilterCombo.getValue() != null
                                    && !deviceFilterCombo.getValue().equals("All Devices")) {
                                contentStream.beginText();
                                contentStream.newLineAtOffset(60, yPosition);
                                contentStream.showText("Device: " + deviceFilterCombo.getValue());
                                contentStream.endText();
                                yPosition -= 12;
                            }
                            if (eventTypeFilterCombo.getValue() != null
                                    && !eventTypeFilterCombo.getValue().equals("All Types")) {
                                contentStream.beginText();
                                contentStream.newLineAtOffset(60, yPosition);
                                contentStream.showText("Event Type: " + eventTypeFilterCombo.getValue());
                                contentStream.endText();
                                yPosition -= 12;
                            }
                        }

                        yPosition -= 10;

                        // Table headers
                        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 9);
                        contentStream.beginText();
                        contentStream.newLineAtOffset(50, yPosition);
                        contentStream.showText("Timestamp");
                        contentStream.endText();

                        contentStream.beginText();
                        contentStream.newLineAtOffset(140, yPosition);
                        contentStream.showText("Type");
                        contentStream.endText();

                        contentStream.beginText();
                        contentStream.newLineAtOffset(210, yPosition);
                        contentStream.showText("Device");
                        contentStream.endText();

                        contentStream.beginText();
                        contentStream.newLineAtOffset(310, yPosition);
                        contentStream.showText("Severity");
                        contentStream.endText();

                        contentStream.beginText();
                        contentStream.newLineAtOffset(380, yPosition);
                        contentStream.showText("Location");
                        contentStream.endText();

                        yPosition -= 15;

                        // Draw line
                        contentStream.moveTo(50, yPosition);
                        contentStream.lineTo(545, yPosition);
                        contentStream.stroke();

                        yPosition -= 10;

                        // Table rows
                        contentStream.setFont(PDType1Font.HELVETICA, 8);
                        List<HistoryEvent> eventsToExport = filteredEvents.isEmpty() ? historyEvents : filteredEvents;
                        int count = 0;
                        int maxEventsPerPage = 30;

                        for (HistoryEvent event : eventsToExport) {
                            if (count >= maxEventsPerPage) {
                                // Add new page
                                contentStream.close();
                                page = new PDPage(PDRectangle.A4);
                                document.addPage(page);
                                contentStream = new PDPageContentStream(document, page);
                                yPosition = 750;
                                count = 0;

                                // Redraw headers on new page
                                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 9);
                                contentStream.beginText();
                                contentStream.newLineAtOffset(50, yPosition);
                                contentStream.showText("Timestamp");
                                contentStream.endText();
                                contentStream.beginText();
                                contentStream.newLineAtOffset(140, yPosition);
                                contentStream.showText("Type");
                                contentStream.endText();
                                contentStream.beginText();
                                contentStream.newLineAtOffset(210, yPosition);
                                contentStream.showText("Device");
                                contentStream.endText();
                                contentStream.beginText();
                                contentStream.newLineAtOffset(310, yPosition);
                                contentStream.showText("Severity");
                                contentStream.endText();
                                contentStream.beginText();
                                contentStream.newLineAtOffset(380, yPosition);
                                contentStream.showText("Location");
                                contentStream.endText();
                                yPosition -= 20;
                                contentStream.setFont(PDType1Font.HELVETICA, 8);
                            }

                            // Timestamp
                            contentStream.beginText();
                            contentStream.newLineAtOffset(50, yPosition);
                            String timestamp = event.getTimestamp().format(DateTimeFormatter.ofPattern("MM/dd HH:mm"));
                            contentStream.showText(timestamp);
                            contentStream.endText();

                            // Type
                            contentStream.beginText();
                            contentStream.newLineAtOffset(140, yPosition);
                            String type = event.getType() != null && event.getType().length() > 10
                                    ? event.getType().substring(0, 10)
                                    : event.getType();
                            contentStream.showText(type != null ? type : "");
                            contentStream.endText();

                            // Device
                            contentStream.beginText();
                            contentStream.newLineAtOffset(210, yPosition);
                            String device = event.getDevice() != null && event.getDevice().length() > 15
                                    ? event.getDevice().substring(0, 15)
                                    : event.getDevice();
                            contentStream.showText(device != null ? device : "");
                            contentStream.endText();

                            // Severity
                            contentStream.beginText();
                            contentStream.newLineAtOffset(310, yPosition);
                            contentStream.showText(event.getSeverity() != null ? event.getSeverity() : "");
                            contentStream.endText();

                            // Location
                            contentStream.beginText();
                            contentStream.newLineAtOffset(380, yPosition);
                            String location = event.getLocation() != null && event.getLocation().length() > 20
                                    ? event.getLocation().substring(0, 20)
                                    : event.getLocation();
                            contentStream.showText(location != null ? location : "");
                            contentStream.endText();

                            yPosition -= 12;
                            count++;
                        }

                        // Footer
                        contentStream.setFont(PDType1Font.HELVETICA, 8);
                        contentStream.beginText();
                        contentStream.newLineAtOffset(50, 30);
                        contentStream.showText("Total Events: " + eventsToExport.size() +
                                " | SafeNest Security System");
                        contentStream.endText();

                        contentStream.close();
                        document.save(file);
                        return true;
                    } catch (Exception e) {
                        e.printStackTrace();
                        return false;
                    }
                }
            };

            exportTask.setOnSucceeded(e -> {
                if (Boolean.TRUE.equals(exportTask.getValue())) {
                    // Log export action
                    logExportAction("PDF");

                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("Export Successful");
                    success.setHeaderText("Events exported successfully");
                    success.setContentText("PDF file saved to: " + file.getAbsolutePath());
                    success.showAndWait();
                } else {
                    showExportError();
                }
            });

            exportTask.setOnFailed(e -> showExportError());

            new Thread(exportTask, "export-pdf").start();
        }
    }

    private void logExportAction(String format) {
        Task<Void> logTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext ctx = ApplicationContext.getInstance();
                    Event event = new Event();
                    event.setDeviceId(0); // No specific device for export action
                    event.setUserId(ctx.getCurrentUser().getUserId());
                    event.setEventType(EventType.EXPORT_REPORT);
                    event.setSeverity(Severity.LOW);
                    event.setResult("User exported event history in " + format + " format. " +
                            (filteredEvents.isEmpty() ? historyEvents.size() : filteredEvents.size())
                            + " events exported.");
                    event.setTimestamp(new Timestamp(System.currentTimeMillis()));
                    ctx.getEventDAO().create(event);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                return null;
            }
        };

        new Thread(logTask, "log-export").start();
    }

    private void showExportError() {
        Platform.runLater(() -> {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Export Failed");
            error.setHeaderText("Failed to export events");
            error.setContentText("An error occurred while exporting the file. Please try again.");
            error.showAndWait();
        });
    }
}
