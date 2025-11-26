package com.safenest.model;

import java.sql.Time;

public class AlertRule {
    private int ruleId;
    private int homeId;
    private String condition;
    private int priority;
    private Time activeFrom;
    private Time activeTo;
    private boolean isActive;

    public AlertRule() {}

    public AlertRule(int homeId, String condition, int priority, Time activeFrom, Time activeTo, boolean isActive) {
        this.homeId = homeId;
        this.condition = condition;
        this.priority = priority;
        this.activeFrom = activeFrom;
        this.activeTo = activeTo;
        this.isActive = isActive;
    }

    // Getters and Setters
    public int getRuleId() { return ruleId; }
    public void setRuleId(int ruleId) { this.ruleId = ruleId; }

    public int getHomeId() { return homeId; }
    public void setHomeId(int homeId) { this.homeId = homeId; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public Time getActiveFrom() { return activeFrom; }
    public void setActiveFrom(Time activeFrom) { this.activeFrom = activeFrom; }

    public Time getActiveTo() { return activeTo; }
    public void setActiveTo(Time activeTo) { this.activeTo = activeTo; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
}