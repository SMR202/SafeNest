package com.example.model;

import java.time.LocalDateTime;

public class HistoryEvent {
    private String id;
    private String type;
    private String message;
    private String location;
    private String severity;
    private LocalDateTime timestamp;
    private String user;
    private String device;

    public HistoryEvent(String id, String type, String message, String location, String severity,
            LocalDateTime timestamp, String user, String device) {
        this.id = id;
        this.type = type;
        this.message = message;
        this.location = location;
        this.severity = severity;
        this.timestamp = timestamp;
        this.user = user;
        this.device = device;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getDevice() {
        return device;
    }

    public void setDevice(String device) {
        this.device = device;
    }
}
