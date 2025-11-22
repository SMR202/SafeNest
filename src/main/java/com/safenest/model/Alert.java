package com.safenest.model;

import java.sql.Timestamp;
import com.safenest.model.enums.AlertStatus;

public class Alert {
    private int alertId;
    private int eventId;
    private String alertType;
    private AlertStatus status;
    private boolean escalated;
    private Timestamp timestamp;
    private Timestamp responseTime;

    public Alert() {}

    // Getters/Setters
    public int getAlertId() { return alertId; }
    public void setAlertId(int alertId) { this.alertId = alertId; }
    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }
    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }
    public AlertStatus getStatus() { return status; }
    public void setStatus(AlertStatus status) { this.status = status; }
    public boolean isEscalated() { return escalated; }
    public void setEscalated(boolean escalated) { this.escalated = escalated; }
    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
    public Timestamp getResponseTime() { return responseTime; }
    public void setResponseTime(Timestamp responseTime) { this.responseTime = responseTime; }
}