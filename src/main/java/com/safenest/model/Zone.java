package com.safenest.model;

public class Zone {
    private int zoneId;
    private int homeId;
    private String name;
    private String description;

    public Zone() {}

    // Getters/Setters
    public int getZoneId() { return zoneId; }
    public void setZoneId(int zoneId) { this.zoneId = zoneId; }
    public int getHomeId() { return homeId; }
    public void setHomeId(int homeId) { this.homeId = homeId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}