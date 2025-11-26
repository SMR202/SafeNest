package com.safenest.model;

import java.sql.Time;

public class Schedule {
    private int scheduleId;
    private int homeId;
    private String action; // "ARM" or "DISARM"
    private Time scheduledTime;
    private String recurrence; // e.g., "DAILY", "WEEKLY"
    private boolean isActive;

    public Schedule() {}

    public Schedule(int homeId, String action, Time scheduledTime, String recurrence, boolean isActive) {
        this.homeId = homeId;
        this.action = action;
        this.scheduledTime = scheduledTime;
        this.recurrence = recurrence;
        this.isActive = isActive;
    }

    // Getters and Setters
    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public int getHomeId() { return homeId; }
    public void setHomeId(int homeId) { this.homeId = homeId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public Time getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(Time scheduledTime) { this.scheduledTime = scheduledTime; }

    public String getRecurrence() { return recurrence; }
    public void setRecurrence(String recurrence) { this.recurrence = recurrence; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}