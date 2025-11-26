package com.safenest.model;

import java.sql.Timestamp;
import com.safenest.model.enums.SystemMode;

public class Home {
    private int homeId;
    private int userId;
    private String address;
    private SystemMode systemMode;
    private Timestamp createdAt;

    public Home() {}

    public Home(int homeId, int userId, String address, SystemMode systemMode, Timestamp createdAt) {
        this.homeId = homeId;
        this.userId = userId;
        this.address = address;
        this.systemMode = systemMode;
        this.createdAt = createdAt;
    }

    // Getters/Setters
    public int getHomeId() { return homeId; }
    public void setHomeId(int homeId) { this.homeId = homeId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public SystemMode getSystemMode() { return systemMode; }
    public void setSystemMode(SystemMode systemMode) { this.systemMode = systemMode; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}