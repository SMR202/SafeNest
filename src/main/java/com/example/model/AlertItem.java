package com.example.model;

import java.time.LocalDateTime;

public class AlertItem {
    private String message;
    private String location;
    private String severity; // "high", "medium", "low"
    private LocalDateTime timestamp;

    public AlertItem(String message, String location, String severity, LocalDateTime timestamp) {
        this.message = message;
        this.location = location;
        this.severity = severity;
        this.timestamp = timestamp;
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
}
