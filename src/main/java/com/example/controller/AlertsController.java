package com.example.controller;

import com.example.mappers.AlertMapper;
import com.example.model.AlertItem;
import com.example.util.ApplicationContext;
import com.example.util.SecurityModeManager;
import com.safenest.dao.AlertDAO;
import com.safenest.dao.DeviceDAO;
import com.safenest.dao.EventDAO;
import com.safenest.model.Alert;
import com.safenest.model.Device;
import com.safenest.model.Event;
import com.safenest.model.Home;
import com.safenest.model.enums.AlertStatus;
import com.safenest.model.enums.EventType;
import com.safenest.model.enums.Severity;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AlertsController {

    // Sidebar Component
    @FXML
    private SidebarController sidebarController;

    // Stats Labels
    @FXML
    private Label totalAlertsLabel;
    @FXML
    private Label highPriorityLabel;
    @FXML
    private Label mediumPriorityLabel;
    @FXML
    private Label lowPriorityLabel;
    private List<AlertItem> allAlerts = new ArrayList<>();
    private Map<AlertItem, Integer> alertIdMap = new HashMap<>(); // Track backend alert IDs
    private String currentFilter = "all";

    // To avoid scheduling twice for the same controller instance
    private boolean demoAlertScheduled = false;


    // Search
    @FXML
    private TextField searchField;

    // Tabs
    @FXML
    private Button tabAll;
    @FXML
    private Button tabHigh;
    @FXML
    private Button tabMedium;
    @FXML
    private Button tabLow;

    // Alerts Container
    @FXML
    private VBox alertsContainer;

    @FXML
    public void initialize() {
        System.out.println("Alerts initialized");

        // Initialize sidebar
        if (sidebarController != null) {
            sidebarController.setActivePage("alerts");
            String currentMode = SecurityModeManager.getInstance().getCurrentMode();
            sidebarController.setSecurityMode(currentMode);
        }

        // Load alerts from database
        loadAlertsFromDatabase();

        // Schedule a demo alert, if the user has enabled alerts
        scheduleDemoAlertIfEnabled();
    }

    private void loadAlertsFromDatabase() {
        Task<List<AlertItem>> task = new Task<>() {
            @Override
            protected List<AlertItem> call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    AlertDAO alertDAO = context.getAlertDAO();
                    EventDAO eventDAO = context.getEventDAO();
                    DeviceDAO deviceDAO = context.getDeviceDAO();

                    List<Alert> backendAlerts = alertDAO.findAll();
                    List<AlertItem> frontendAlerts = new ArrayList<>();
                    alertIdMap.clear();

                    for (Alert alert : backendAlerts) {
                        // Skip resolved and acknowledged alerts
                        if (alert.getStatus() == AlertStatus.RESOLVED ||
                                alert.getStatus() == AlertStatus.ACKNOWLEDGED) {
                            continue;
                        }

                        // Get associated event
                        Event event = eventDAO.findById(alert.getEventId());
                        if (event == null)
                            continue;

                        // Get device location
                        Device device = deviceDAO.findById(event.getDeviceId());
                        String location = device != null ? device.getLocation() : "Unknown";

                        // Convert to frontend model
                        AlertItem frontendAlert = AlertMapper.toFrontendAlert(alert, event, location);
                        if (frontendAlert != null) {
                            frontendAlerts.add(frontendAlert);
                            alertIdMap.put(frontendAlert, alert.getAlertId());
                        }
                    }

                    return frontendAlerts;

                } catch (Exception e) {
                    e.printStackTrace();
                    return new ArrayList<>();
                }
            }
        };

        task.setOnSucceeded(e -> {
            allAlerts = task.getValue();
            updateStats();
            populateAlerts();
        });

        task.setOnFailed(e -> {
            System.err.println("Failed to load alerts: " + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    /**
     * Schedules a one-time demo alert 30 seconds from now,
     * but only if the user has enabled alerts in Settings
     * and at least one device exists for the current home.
     */
    private void scheduleDemoAlertIfEnabled() {
        if (demoAlertScheduled) {
            return; // already scheduled for this controller instance
        }

        ApplicationContext context = ApplicationContext.getInstance();
        if (!context.isAlertsSimulationEnabled()) {
            System.out.println("Demo alerts are disabled – not scheduling simulation.");
            return;
        }

        Home home = context.getCurrentHome();
        if (home == null) {
            System.out.println("No current home set – cannot schedule demo alert.");
            return;
        }

        demoAlertScheduled = true;

        PauseTransition delay = new PauseTransition(Duration.seconds(30));
        delay.setOnFinished(e -> triggerDemoAlert());
        delay.play();
    }

    /**
     * Actually creates an Event + Alert in the database for a real device,
     * then reloads the alerts list.
     */
    private void triggerDemoAlert() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();

                    // Check again in case user turned it off while we were waiting
                    if (!context.isAlertsSimulationEnabled()) {
                        System.out.println("Demo alerts disabled at trigger time – skipping.");
                        return null;
                    }

                    Home home = context.getCurrentHome();
                    if (home == null) {
                        System.out.println("No current home – skipping demo alert.");
                        return null;
                    }

                    DeviceDAO deviceDAO = context.getDeviceDAO();
                    EventDAO eventDAO = context.getEventDAO();
                    AlertDAO alertDAO = context.getAlertDAO();

                    // Ensure at least one device exists
                    java.util.List<Device> devices = deviceDAO.findByHomeId(home.getHomeId());
                    if (devices == null || devices.isEmpty()) {
                        System.out.println("No devices for this home – skipping demo alert.");
                        return null;
                    }

                    // Pick a random device from enrolled devices
                    java.util.Random random = new java.util.Random();
                    Device device = devices.get(random.nextInt(devices.size()));

                    // Pick a random event type and severity
                    EventType[] possibleTypes = {
                            EventType.MOTION,
                            EventType.DOOR_OPEN,
                            EventType.WINDOW_BREACH
                    };
                    Severity[] possibleSeverities = {
                            Severity.LOW,
                            Severity.MEDIUM,
                            Severity.HIGH
                    };

                    EventType chosenType = possibleTypes[random.nextInt(possibleTypes.length)];
                    Severity chosenSeverity = possibleSeverities[random.nextInt(possibleSeverities.length)];

                    // Create a simulated Event
                    Event event = new Event();
                    event.setDeviceId(device.getDeviceId());
                    event.setEventType(chosenType);
                    event.setSeverity(chosenSeverity);
                    event.setResult(
                            "Simulated " +
                                    chosenType.name().toLowerCase().replace('_', ' ') +
                                    " detected (demo)"
                    );

                    event = eventDAO.create(event);
                    if (event == null) {
                        System.out.println("Failed to create demo event.");
                        return null;
                    }

                    // Create an Alert linked to that event
                    Alert alert = new Alert();
                    alert.setEventId(event.getEventId());
                    alert.setAlertType("DEMO_" + chosenType.name());
                    alert.setStatus(AlertStatus.PENDING);
                    alert.setEscalated(false);

                    alertDAO.create(alert);
                    System.out.println("Demo alert created successfully for device: " + device.getName());

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            // Refresh alerts so the new one appears
            loadAlertsFromDatabase();
        });

        task.setOnFailed(e -> {
            System.err.println("Failed to create demo alert: " + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    private void updateStats() {
        totalAlertsLabel.setText(String.valueOf(allAlerts.size()));

        long highCount = allAlerts.stream().filter(a -> a.getSeverity().equals("high")).count();
        long mediumCount = allAlerts.stream().filter(a -> a.getSeverity().equals("medium")).count();
        long lowCount = allAlerts.stream().filter(a -> a.getSeverity().equals("low")).count();

        highPriorityLabel.setText(String.valueOf(highCount));
        mediumPriorityLabel.setText(String.valueOf(mediumCount));
        lowPriorityLabel.setText(String.valueOf(lowCount));
    }

    private void populateAlerts() {
        alertsContainer.getChildren().clear();

        List<AlertItem> filteredAlerts = allAlerts.stream()
                .filter(alert -> {
                    if (currentFilter.equals("all"))
                        return true;
                    return alert.getSeverity().equals(currentFilter);
                })
                .collect(Collectors.toList());

        if (filteredAlerts.isEmpty()) {
            // Show empty state
            VBox emptyState = new VBox();
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setSpacing(12);
            emptyState.setPadding(new Insets(48));
            emptyState.getStyleClass().add("stat-card");

            FontAwesomeIconView checkIcon = new FontAwesomeIconView();
            checkIcon.setGlyphName("CHECK_CIRCLE");
            checkIcon.setSize("48");
            checkIcon.getStyleClass().add("text-green");

            Label emptyTitle = new Label("All Clear!");
            emptyTitle.getStyleClass().add("page-title");

            Label emptySubtitle = new Label("No alerts at the moment");
            emptySubtitle.getStyleClass().add("page-subtitle");

            emptyState.getChildren().addAll(checkIcon, emptyTitle, emptySubtitle);
            alertsContainer.getChildren().add(emptyState);
        } else {
            for (AlertItem alert : filteredAlerts) {
                alertsContainer.getChildren().add(createAlertCard(alert));
            }
        }
    }

    private VBox createAlertCard(AlertItem alert) {
        VBox card = new VBox();
        card.setSpacing(0);
        card.getStyleClass().add("stat-card");

        String borderClass = switch (alert.getSeverity()) {
            case "high" -> "alert-card-high";
            case "medium" -> "alert-card-medium";
            default -> "alert-card-low";
        };
        card.getStyleClass().add(borderClass);

        HBox content = new HBox();
        content.setSpacing(16);
        content.setPadding(new Insets(16));
        content.setAlignment(Pos.TOP_LEFT);

        // Icon
        StackPane iconBox = new StackPane();
        iconBox.getStyleClass().add("alert-icon-box");
        String iconBgClass = switch (alert.getSeverity()) {
            case "high" -> "alert-icon-high";
            case "medium" -> "alert-icon-medium";
            default -> "alert-icon-low";
        };
        iconBox.getStyleClass().add(iconBgClass);
        iconBox.setPadding(new Insets(12));

        FontAwesomeIconView icon = new FontAwesomeIconView();
        icon.setGlyphName("WARNING");
        icon.setSize("20");
        icon.getStyleClass().add("alert-icon-fa");
        iconBox.getChildren().add(icon);

        // Content
        VBox contentBox = new VBox();
        contentBox.setSpacing(8);
        HBox.setHgrow(contentBox, Priority.ALWAYS);

        // Header
        HBox header = new HBox();
        header.setSpacing(12);
        header.setAlignment(Pos.CENTER_LEFT);

        Label message = new Label(alert.getMessage());
        message.getStyleClass().add("alert-message");
        HBox.setHgrow(message, Priority.ALWAYS);

        Label badge = new Label(alert.getSeverity());
        badge.getStyleClass().add("alert-severity-badge");
        String badgeClass = switch (alert.getSeverity()) {
            case "high" -> "badge-high";
            case "medium" -> "badge-medium";
            default -> "badge-low";
        };
        badge.getStyleClass().add(badgeClass);

        header.getChildren().addAll(message, badge);

        // Details
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, h:mm a");
        Label details = new Label(alert.getLocation() + " • " + alert.getTimestamp().format(formatter));
        details.getStyleClass().add("alert-details");

        // Actions
        HBox actions = new HBox();
        actions.setSpacing(8);
        actions.setPadding(new Insets(8, 0, 0, 0));

        Button resolveBtn = new Button();
        resolveBtn.getStyleClass().add("alert-btn-resolve");
        HBox resolveContent = new HBox();
        resolveContent.setSpacing(8);
        resolveContent.setAlignment(Pos.CENTER);
        FontAwesomeIconView resolveIcon = new FontAwesomeIconView();
        resolveIcon.setGlyphName("CHECK_CIRCLE");
        resolveIcon.setSize("14");
        Label resolveLabel = new Label("Mark as Resolved");
        resolveContent.getChildren().addAll(resolveIcon, resolveLabel);
        resolveBtn.setGraphic(resolveContent);
        resolveBtn.setOnAction(e -> markAsResolved(alert));

        Button dismissBtn = new Button();
        dismissBtn.getStyleClass().add("alert-btn-dismiss");
        HBox dismissContent = new HBox();
        dismissContent.setSpacing(8);
        dismissContent.setAlignment(Pos.CENTER);
        FontAwesomeIconView dismissIcon = new FontAwesomeIconView();
        dismissIcon.setGlyphName("TRASH");
        dismissIcon.setSize("14");
        Label dismissLabel = new Label("Dismiss");
        dismissContent.getChildren().addAll(dismissIcon, dismissLabel);
        dismissBtn.setGraphic(dismissContent);
        dismissBtn.setOnAction(e -> dismissAlert(alert));

        actions.getChildren().addAll(resolveBtn, dismissBtn);

        contentBox.getChildren().addAll(header, details, actions);
        content.getChildren().addAll(iconBox, contentBox);
        card.getChildren().add(content);

        return card;
    }

    private void markAsResolved(AlertItem alert) {
        Integer alertId = alertIdMap.get(alert);
        if (alertId == null)
            return;

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    AlertDAO alertDAO = context.getAlertDAO();
                    return alertDAO.updateStatus(alertId, AlertStatus.RESOLVED);
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                allAlerts.remove(alert);
                alertIdMap.remove(alert);
                updateStats();
                populateAlerts();
                System.out.println("Alert resolved: " + alert.getMessage());
            }
        });

        new Thread(task).start();
    }

    private void dismissAlert(AlertItem alert) {
        Integer alertId = alertIdMap.get(alert);
        if (alertId == null)
            return;

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() {
                try {
                    ApplicationContext context = ApplicationContext.getInstance();
                    AlertDAO alertDAO = context.getAlertDAO();
                    return alertDAO.updateStatus(alertId, AlertStatus.ACKNOWLEDGED);
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        };

        task.setOnSucceeded(e -> {
            if (task.getValue()) {
                allAlerts.remove(alert);
                alertIdMap.remove(alert);
                updateStats();
                populateAlerts();
                System.out.println("Alert dismissed: " + alert.getMessage());
            }
        });

        new Thread(task).start();
    }

    @FXML
    private void handleTabAll() {
        setActiveTab(tabAll);
        currentFilter = "all";
        populateAlerts();
    }

    @FXML
    private void handleTabHigh() {
        setActiveTab(tabHigh);
        currentFilter = "high";
        populateAlerts();
    }

    @FXML
    private void handleTabMedium() {
        setActiveTab(tabMedium);
        currentFilter = "medium";
        populateAlerts();
    }

    @FXML
    private void handleTabLow() {
        setActiveTab(tabLow);
        currentFilter = "low";
        populateAlerts();
    }

    private void setActiveTab(Button activeTab) {
        tabAll.getStyleClass().remove("tab-btn-active");
        tabHigh.getStyleClass().remove("tab-btn-active");
        tabMedium.getStyleClass().remove("tab-btn-active");
        tabLow.getStyleClass().remove("tab-btn-active");

        if (!activeTab.getStyleClass().contains("tab-btn-active")) {
            activeTab.getStyleClass().add("tab-btn-active");
        }
    }
}
