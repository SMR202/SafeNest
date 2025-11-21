package com.example.model;

import java.util.List;

public class Schedule {
    private String id;
    private String name;
    private String description;
    private String time;
    private List<String> days;
    private String action;
    private boolean enabled;

    public Schedule(String id, String name, String description, String time, List<String> days, String action,
            boolean enabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.time = time;
        this.days = days;
        this.action = action;
        this.enabled = enabled;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public List<String> getDays() {
        return days;
    }

    public void setDays(List<String> days) {
        this.days = days;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
