package com.safenest.model;

import java.sql.Timestamp;
import com.safenest.model.enums.DeviceType;
import com.safenest.model.enums.DeviceStatus;

public abstract class Device {
    protected int deviceId;
    protected int homeId;
    protected Integer zoneId; // Integer to allow null
    protected DeviceType deviceType;
    protected String name;
    protected String model;
    protected DeviceStatus status;
    protected String location;
    protected Timestamp enrolledAt;
    protected Timestamp lastSeen;

    public Device() {}

    // Getters/Setters
    public int getDeviceId() { return deviceId; }
    public void setDeviceId(int deviceId) { this.deviceId = deviceId; }
    public int getHomeId() { return homeId; }
    public void setHomeId(int homeId) { this.homeId = homeId; }
    public Integer getZoneId() { return zoneId; }
    public void setZoneId(Integer zoneId) { this.zoneId = zoneId; }
    public DeviceType getDeviceType() { return deviceType; }
    public void setDeviceType(DeviceType deviceType) { this.deviceType = deviceType; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public DeviceStatus getStatus() { return status; }
    public void setStatus(DeviceStatus status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Timestamp getEnrolledAt() { return enrolledAt; }
    public void setEnrolledAt(Timestamp enrolledAt) { this.enrolledAt = enrolledAt; }
    public Timestamp getLastSeen() { return lastSeen; }
    public void setLastSeen(Timestamp lastSeen) { this.lastSeen = lastSeen; }
}