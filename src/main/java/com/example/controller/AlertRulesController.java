package com.example.controller;

import com.example.util.ApplicationContext;
import com.safenest.dao.AlertRuleDAO;
import com.safenest.dao.EventDAO;
import com.safenest.dao.NotificationChannelDAO;
import com.safenest.model.AlertRule;
import com.safenest.model.Event;
import com.safenest.model.Home;
import com.safenest.model.NotificationChannel;
import com.safenest.model.User;
import com.safenest.model.enums.ChannelType;
import com.safenest.model.enums.EventType;
import com.safenest.model.enums.Severity;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.sql.Timestamp;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AlertRulesController {

    @FXML
    private VBox rulesContainer;

    @FXML
    private VBox channelsContainer;

    private ApplicationContext ctx;
    private AlertRuleDAO alertRuleDAO;
    private NotificationChannelDAO notificationChannelDAO;
    private EventDAO eventDAO;

    private List<AlertRule> rules;
    private List<NotificationChannel> channels;

    @FXML
    public void initialize() {
        ctx = ApplicationContext.getInstance();
        alertRuleDAO = ctx.getAlertRuleDAO();
        notificationChannelDAO = ctx.getNotificationChannelDAO();
        eventDAO = ctx.getEventDAO();

        loadData();
    }

    private void loadData() {
        Task<Void> loadTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                Home currentHome = ctx.getCurrentHome();
                User currentUser = ctx.getCurrentUser();

                if (currentHome != null) {
                    rules = alertRuleDAO.findByHomeId(currentHome.getHomeId());
                } else {
                    rules = new ArrayList<>();
                }

                if (currentUser != null) {
                    channels = notificationChannelDAO.findByUserId(currentUser.getUserId());
                } else {
                    channels = new ArrayList<>();
                }

                Platform.runLater(() -> {
                    displayRules();
                    displayChannels();
                });

                return null;
            }
        };

        loadTask.setOnFailed(e -> {
            showError("Failed to load alert rules", loadTask.getException().getMessage());
        });

        new Thread(loadTask).start();
    }

    private void displayRules() {
        rulesContainer.getChildren().clear();

        if (rules.isEmpty()) {
            Label emptyLabel = new Label("No alert rules configured. Click 'Add Rule' to create one.");
            emptyLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");
            VBox emptyBox = new VBox(emptyLabel);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(40));
            rulesContainer.getChildren().add(emptyBox);
            return;
        }

        for (AlertRule rule : rules) {
            rulesContainer.getChildren().add(createRuleCard(rule));
        }
    }

    private HBox createRuleCard(AlertRule rule) {
        HBox card = new HBox(16);
        card.getStyleClass().add("device-card");
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER_LEFT);

        // Status indicator
        VBox statusBox = new VBox(5);
        statusBox.setAlignment(Pos.CENTER);
        FontAwesomeIconView statusIcon = new FontAwesomeIconView(
                rule.isActive() ? FontAwesomeIcon.CHECK_CIRCLE : FontAwesomeIcon.CIRCLE);
        statusIcon.setSize("24");
        statusIcon.setFill(rule.isActive() ? Color.web("#10b981") : Color.web("#9ca3af"));
        Label statusLabel = new Label(rule.isActive() ? "Active" : "Inactive");
        statusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #6b7280;");
        statusBox.getChildren().addAll(statusIcon, statusLabel);

        // Rule details
        VBox detailsBox = new VBox(8);
        detailsBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        Label conditionLabel = new Label(rule.getCondition());
        conditionLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 600; -fx-text-fill: #111827;");

        HBox infoRow = new HBox(20);
        infoRow.setAlignment(Pos.CENTER_LEFT);

        // Time range
        HBox timeBox = new HBox(5);
        FontAwesomeIconView clockIcon = new FontAwesomeIconView(FontAwesomeIcon.CLOCK_ALT);
        clockIcon.setSize("14");
        clockIcon.setFill(Color.web("#6b7280"));
        String timeRange = formatTimeFromSqlTime(rule.getActiveFrom()) + " - "
                + formatTimeFromSqlTime(rule.getActiveTo());
        Label timeLabel = new Label(timeRange);
        timeLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280;");
        timeBox.getChildren().addAll(clockIcon, timeLabel);

        // Priority
        HBox priorityBox = new HBox(5);
        FontAwesomeIconView priorityIcon = new FontAwesomeIconView(FontAwesomeIcon.EXCLAMATION);
        priorityIcon.setSize("14");
        priorityIcon.setFill(getPriorityColor(rule.getPriority()));
        Label priorityLabel = new Label("Priority: " + rule.getPriority());
        priorityLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280;");
        priorityBox.getChildren().addAll(priorityIcon, priorityLabel);

        infoRow.getChildren().addAll(timeBox, priorityBox);

        // Channels
        HBox channelsRow = new HBox(5);
        channelsRow.setAlignment(Pos.CENTER_LEFT);
        FontAwesomeIconView channelIcon = new FontAwesomeIconView(FontAwesomeIcon.PAPER_PLANE);
        channelIcon.setSize("14");
        channelIcon.setFill(Color.web("#6b7280"));

        List<Integer> channelIds = alertRuleDAO.getChannelsForRule(rule.getRuleId());
        List<String> channelLabels = new ArrayList<>();
        for (Integer channelId : channelIds) {
            channels.stream()
                    .filter(c -> c.getChannelId() == channelId)
                    .findFirst()
                    .ifPresent(c -> channelLabels.add(c.getChannelType().toString()));
        }

        Label channelsLabel = new Label(channelLabels.isEmpty() ? "No channels" : String.join(", ", channelLabels));
        channelsLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280;");
        channelsRow.getChildren().addAll(channelIcon, channelsLabel);

        detailsBox.getChildren().addAll(conditionLabel, infoRow, channelsRow);

        // Action buttons
        HBox actionsBox = new HBox(8);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        Button editBtn = new Button("Edit");
        editBtn.getStyleClass().add("secondary-btn");
        editBtn.setOnAction(e -> handleEditRule(rule));

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("danger-btn");
        deleteBtn.setOnAction(e -> handleDeleteRule(rule));

        Button testBtn = new Button("Test");
        testBtn.getStyleClass().add("secondary-btn");
        testBtn.setOnAction(e -> handleTestRule(rule));

        actionsBox.getChildren().addAll(testBtn, editBtn, deleteBtn);

        card.getChildren().addAll(statusBox, detailsBox, actionsBox);
        return card;
    }

    private void displayChannels() {
        channelsContainer.getChildren().clear();

        if (channels.isEmpty()) {
            Label emptyLabel = new Label("No notification channels configured. Click 'Add Channel' to create one.");
            emptyLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 14px;");
            VBox emptyBox = new VBox(emptyLabel);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(40));
            channelsContainer.getChildren().add(emptyBox);
            return;
        }

        for (NotificationChannel channel : channels) {
            channelsContainer.getChildren().add(createChannelCard(channel));
        }
    }

    private HBox createChannelCard(NotificationChannel channel) {
        HBox card = new HBox(16);
        card.getStyleClass().add("device-card");
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);

        // Channel icon
        FontAwesomeIcon iconType = switch (channel.getChannelType()) {
            case SMS -> FontAwesomeIcon.MOBILE;
            case EMAIL -> FontAwesomeIcon.ENVELOPE;
            case PUSH -> FontAwesomeIcon.BELL;
        };
        FontAwesomeIconView icon = new FontAwesomeIconView(iconType);
        icon.setSize("24");
        icon.setFill(channel.isEnabled() ? Color.web("#10b981") : Color.web("#9ca3af"));

        // Channel details
        VBox detailsBox = new VBox(4);
        HBox.setHgrow(detailsBox, Priority.ALWAYS);

        Label typeLabel = new Label(channel.getChannelType().toString());
        typeLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600; -fx-text-fill: #111827;");

        Label recipientLabel = new Label(channel.getRecipient());
        recipientLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6b7280;");

        detailsBox.getChildren().addAll(typeLabel, recipientLabel);

        // Toggle and actions
        HBox actionsBox = new HBox(12);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);

        CheckBox enabledCheck = new CheckBox("Enabled");
        enabledCheck.setSelected(channel.isEnabled());
        enabledCheck.setOnAction(e -> handleToggleChannel(channel, enabledCheck.isSelected()));

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("danger-btn");
        deleteBtn.setOnAction(e -> handleDeleteChannel(channel));

        actionsBox.getChildren().addAll(enabledCheck, deleteBtn);

        card.getChildren().addAll(icon, detailsBox, actionsBox);
        return card;
    }

    @FXML
    private void handleAddRule() {
        showRuleDialog(null);
    }

    private void handleEditRule(AlertRule rule) {
        showRuleDialog(rule);
    }

    private void handleDeleteRule(AlertRule rule) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Delete Alert Rule");
        confirmDialog.setHeaderText("Delete rule: " + rule.getCondition());
        confirmDialog.setContentText("Are you sure you want to delete this alert rule? This action cannot be undone.");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Task<Void> deleteTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    int ruleId = rule.getRuleId();
                    logRuleChange("deleted", ruleId);
                    alertRuleDAO.clearChannelsForRule(ruleId);
                    alertRuleDAO.delete(ruleId);
                    return null;
                }
            };
            deleteTask.setOnSucceeded(e -> {
                showInfo("Alert rule deleted successfully");
                loadData();
            });

            deleteTask.setOnFailed(e -> {
                showError("Failed to delete alert rule", deleteTask.getException().getMessage());
            });

            new Thread(deleteTask).start();
        }
    }

    private void handleTestRule(AlertRule rule) {
        Alert testDialog = new Alert(Alert.AlertType.INFORMATION);
        testDialog.setTitle("Test Alert Rule");
        testDialog.setHeaderText("Test: " + rule.getCondition());
        testDialog.setContentText("This would trigger notifications to:\n" +
                getChannelDescriptions(rule.getRuleId()));
        testDialog.showAndWait();
    }

    @FXML
    private void handleAddChannel() {
        showChannelDialog(null);
    }

    private void handleToggleChannel(NotificationChannel channel, boolean enabled) {
        channel.setEnabled(enabled);
        Task<Void> updateTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                notificationChannelDAO.update(channel);
                return null;
            }
        };

        updateTask.setOnFailed(e -> {
            showError("Failed to update channel", updateTask.getException().getMessage());
            loadData();
        });

        new Thread(updateTask).start();
    }

    private void handleDeleteChannel(NotificationChannel channel) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Delete Notification Channel");
        confirmDialog.setHeaderText("Delete channel: " + channel.getChannelType() + " - " + channel.getRecipient());
        confirmDialog.setContentText("Are you sure you want to delete this channel?");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Task<Void> deleteTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    notificationChannelDAO.delete(channel.getChannelId());
                    return null;
                }
            };

            deleteTask.setOnSucceeded(e -> {
                showInfo("Notification channel deleted successfully");
                loadData();
            });

            deleteTask.setOnFailed(e -> {
                showError("Failed to delete channel", deleteTask.getException().getMessage());
            });

            new Thread(deleteTask).start();
        }
    }

    private void showRuleDialog(AlertRule existingRule) {
        Dialog<AlertRule> dialog = new Dialog<>();
        dialog.setTitle(existingRule == null ? "Add Alert Rule" : "Edit Alert Rule");
        dialog.setHeaderText(existingRule == null ? "Create a new alert rule" : "Edit alert rule");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField conditionField = new TextField();
        conditionField.setPromptText("e.g., MOTION, DOOR_OPENED");
        if (existingRule != null) {
            conditionField.setText(existingRule.getCondition());
        }

        Spinner<Integer> fromHourSpinner = new Spinner<>(0, 23, 0);
        Spinner<Integer> fromMinuteSpinner = new Spinner<>(0, 59, 0);
        Spinner<Integer> toHourSpinner = new Spinner<>(0, 23, 23);
        Spinner<Integer> toMinuteSpinner = new Spinner<>(0, 59, 59);

        if (existingRule != null) {
            LocalTime activeFrom = existingRule.getActiveFrom().toLocalTime();
            LocalTime activeTo = existingRule.getActiveTo().toLocalTime();
            fromHourSpinner.getValueFactory().setValue(activeFrom.getHour());
            fromMinuteSpinner.getValueFactory().setValue(activeFrom.getMinute());
            toHourSpinner.getValueFactory().setValue(activeTo.getHour());
            toMinuteSpinner.getValueFactory().setValue(activeTo.getMinute());
        }

        HBox fromTimeBox = new HBox(5, fromHourSpinner, new Label(":"), fromMinuteSpinner);
        HBox toTimeBox = new HBox(5, toHourSpinner, new Label(":"), toMinuteSpinner);

        Spinner<Integer> prioritySpinner = new Spinner<>(1, 10, existingRule != null ? existingRule.getPriority() : 5);

        CheckBox activeCheck = new CheckBox();
        activeCheck.setSelected(existingRule == null || existingRule.isActive());

        // Channel selection
        VBox channelsBox = new VBox(5);
        List<CheckBox> channelChecks = new ArrayList<>();
        List<Integer> existingChannelIds = existingRule != null
                ? alertRuleDAO.getChannelsForRule(existingRule.getRuleId())
                : new ArrayList<>();

        for (NotificationChannel channel : channels) {
            CheckBox checkBox = new CheckBox(channel.getChannelType() + " - " + channel.getRecipient());
            checkBox.setUserData(channel.getChannelId());
            checkBox.setSelected(existingChannelIds.contains(channel.getChannelId()));
            channelChecks.add(checkBox);
            channelsBox.getChildren().add(checkBox);
        }

        grid.add(new Label("Condition:"), 0, 0);
        grid.add(conditionField, 1, 0);
        grid.add(new Label("Active From:"), 0, 1);
        grid.add(fromTimeBox, 1, 1);
        grid.add(new Label("Active To:"), 0, 2);
        grid.add(toTimeBox, 1, 2);
        grid.add(new Label("Priority:"), 0, 3);
        grid.add(prioritySpinner, 1, 3);
        grid.add(new Label("Active:"), 0, 4);
        grid.add(activeCheck, 1, 4);
        grid.add(new Label("Channels:"), 0, 5);
        grid.add(new ScrollPane(channelsBox), 1, 5);

        dialog.getDialogPane().setContent(grid);

        Platform.runLater(conditionField::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String condition = conditionField.getText().trim();
                if (condition.isEmpty()) {
                    showError("Validation Error", "Condition cannot be empty");
                    return null;
                }

                LocalTime activeFrom = LocalTime.of(fromHourSpinner.getValue(), fromMinuteSpinner.getValue());
                LocalTime activeTo = LocalTime.of(toHourSpinner.getValue(), toMinuteSpinner.getValue());

                if (!activeFrom.isBefore(activeTo)) {
                    showError("Validation Error", "Active From time must be before Active To time");
                    return null;
                }

                List<Integer> selectedChannels = channelChecks.stream()
                        .filter(CheckBox::isSelected)
                        .map(cb -> (Integer) cb.getUserData())
                        .collect(Collectors.toList());

                if (selectedChannels.isEmpty()) {
                    showError("Validation Error", "At least one notification channel must be selected");
                    return null;
                }

                AlertRule rule = existingRule != null ? existingRule : new AlertRule();
                rule.setHomeId(ctx.getCurrentHome().getHomeId());
                rule.setCondition(condition);
                rule.setActiveFrom(java.sql.Time.valueOf(activeFrom));
                rule.setActiveTo(java.sql.Time.valueOf(activeTo));
                rule.setPriority(prioritySpinner.getValue());
                rule.setActive(activeCheck.isSelected());

                return rule;
            }
            return null;
        });

        Optional<AlertRule> result = dialog.showAndWait();
        result.ifPresent(rule -> {
            List<Integer> selectedChannels = channelChecks.stream()
                    .filter(CheckBox::isSelected)
                    .map(cb -> (Integer) cb.getUserData())
                    .collect(Collectors.toList());

            confirmAndSaveRule(rule, selectedChannels, existingRule == null);
        });
    }

    private void confirmAndSaveRule(AlertRule rule, List<Integer> selectedChannels, boolean isNew) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Alert Rule");
        confirmDialog.setHeaderText(isNew ? "Create Alert Rule?" : "Update Alert Rule?");

        String channelList = selectedChannels.stream()
                .map(id -> channels.stream()
                        .filter(c -> c.getChannelId() == id)
                        .map(c -> c.getChannelType() + " (" + c.getRecipient() + ")")
                        .findFirst()
                        .orElse("Unknown"))
                .collect(Collectors.joining(", "));

        confirmDialog.setContentText(String.format(
                "Condition: %s\nActive: %s - %s\nPriority: %d\nStatus: %s\nChannels: %s",
                rule.getCondition(),
                formatTimeFromSqlTime(rule.getActiveFrom()),
                formatTimeFromSqlTime(rule.getActiveTo()),
                rule.getPriority(),
                rule.isActive() ? "Active" : "Inactive",
                channelList));

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            saveRule(rule, selectedChannels, isNew);
        }
    }

    private void saveRule(AlertRule rule, List<Integer> selectedChannels, boolean isNew) {
        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (isNew) {
                    AlertRule createdRule = alertRuleDAO.create(rule);
                    rule.setRuleId(createdRule.getRuleId());
                } else {
                    alertRuleDAO.update(rule);
                    alertRuleDAO.clearChannelsForRule(rule.getRuleId());
                }

                for (Integer channelId : selectedChannels) {
                    alertRuleDAO.addChannelToRule(rule.getRuleId(), channelId);
                }

                logRuleChange(isNew ? "created" : "updated", rule.getRuleId());
                return null;
            }
        };

        saveTask.setOnSucceeded(e -> {
            showInfo("Alert rule saved successfully");
            loadData();
        });

        saveTask.setOnFailed(e -> {
            showError("Failed to save alert rule", saveTask.getException().getMessage());
        });

        new Thread(saveTask).start();
    }

    private void showChannelDialog(NotificationChannel existingChannel) {
        Dialog<NotificationChannel> dialog = new Dialog<>();
        dialog.setTitle(existingChannel == null ? "Add Notification Channel" : "Edit Notification Channel");
        dialog.setHeaderText(
                existingChannel == null ? "Create a new notification channel" : "Edit notification channel");

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<ChannelType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(ChannelType.values());
        if (existingChannel != null) {
            typeCombo.setValue(existingChannel.getChannelType());
        } else {
            typeCombo.setValue(ChannelType.EMAIL);
        }

        TextField recipientField = new TextField();
        recipientField.setPromptText("Email, phone number, or device ID");
        if (existingChannel != null) {
            recipientField.setText(existingChannel.getRecipient());
        }

        CheckBox enabledCheck = new CheckBox();
        enabledCheck.setSelected(existingChannel == null || existingChannel.isEnabled());

        grid.add(new Label("Type:"), 0, 0);
        grid.add(typeCombo, 1, 0);
        grid.add(new Label("Recipient:"), 0, 1);
        grid.add(recipientField, 1, 1);
        grid.add(new Label("Enabled:"), 0, 2);
        grid.add(enabledCheck, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Platform.runLater(recipientField::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String recipient = recipientField.getText().trim();
                if (recipient.isEmpty()) {
                    showError("Validation Error", "Recipient cannot be empty");
                    return null;
                }

                ChannelType type = typeCombo.getValue();
                if (type == ChannelType.EMAIL && !recipient.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    showError("Validation Error", "Invalid email address");
                    return null;
                }

                if (type == ChannelType.SMS && !recipient.matches("^\\+?[0-9]{10,15}$")) {
                    showError("Validation Error", "Invalid phone number. Use format: +1234567890");
                    return null;
                }

                NotificationChannel channel = existingChannel != null ? existingChannel : new NotificationChannel();
                channel.setUserId(ctx.getCurrentUser().getUserId());
                channel.setChannelType(type);
                channel.setRecipient(recipient);
                channel.setEnabled(enabledCheck.isSelected());

                return channel;
            }
            return null;
        });

        Optional<NotificationChannel> result = dialog.showAndWait();
        result.ifPresent(channel -> {
            Task<Void> saveTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    if (existingChannel == null) {
                        notificationChannelDAO.create(channel);
                    } else {
                        notificationChannelDAO.update(channel);
                    }
                    return null;
                }
            };

            saveTask.setOnSucceeded(e -> {
                showInfo("Notification channel saved successfully");
                loadData();
            });

            saveTask.setOnFailed(e -> {
                showError("Failed to save channel", saveTask.getException().getMessage());
            });

            new Thread(saveTask).start();
        });
    }

    private void logRuleChange(String action, int ruleId) {
        try {
            AlertRule rule = alertRuleDAO.findById(ruleId);
            if (rule == null)
                return;

            Event event = new Event();
            event.setDeviceId(0); // No specific device for rule changes
            event.setUserId(ctx.getCurrentUser().getUserId());
            event.setEventType(EventType.ALERT_RULE_CHANGED);
            event.setTimestamp(new Timestamp(System.currentTimeMillis()));

            String channelList = getChannelDescriptions(ruleId);
            event.setResult(String.format(
                    "Alert rule %s: '%s' active %s-%s priority %d channels: %s",
                    action,
                    rule.getCondition(),
                    formatTimeFromSqlTime(rule.getActiveFrom()),
                    formatTimeFromSqlTime(rule.getActiveTo()),
                    rule.getPriority(),
                    channelList));
            event.setSeverity(Severity.LOW);

            eventDAO.create(event);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getChannelDescriptions(int ruleId) {
        List<Integer> channelIds = alertRuleDAO.getChannelsForRule(ruleId);
        return channelIds.stream()
                .map(id -> channels.stream()
                        .filter(c -> c.getChannelId() == id)
                        .map(c -> c.getChannelType() + "(" + c.getRecipient() + ")")
                        .findFirst()
                        .orElse("Unknown"))
                .collect(Collectors.joining(", "));
    }

    private String formatTimeFromSqlTime(java.sql.Time time) {
        if (time == null)
            return "";
        return time.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private Color getPriorityColor(int priority) {
        if (priority >= 8)
            return Color.RED;
        if (priority >= 5)
            return Color.ORANGE;
        return Color.GREEN;
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
