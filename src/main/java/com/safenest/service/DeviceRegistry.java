package com.safenest.service;

import com.safenest.dao.impl.DeviceDAOImpl;
import com.safenest.model.Device;
import com.safenest.model.enums.DeviceStatus;
import com.safenest.model.enums.DeviceType;
import com.safenest.model.Sensor; // For mock creation
import java.sql.Timestamp;
import java.util.List;

public class DeviceRegistry {

    private DeviceDAOImpl deviceDAO;

    public DeviceRegistry() {
        this.deviceDAO = new DeviceDAOImpl();
    }

    /**
     * Registers a new device in the system.
     */
    public Device registerDevice(Device device) {
        try {
            if (!validateDevice(device)) {
                System.out.println("Device validation failed.");
                return null;
            }

            device.setEnrolledAt(new Timestamp(System.currentTimeMillis()));
            device.setStatus(DeviceStatus.ONLINE);

            Device savedDevice = deviceDAO.create(device);
            if (savedDevice != null) {
                System.out.println("Device registered: " + savedDevice.getName());
            }
            return savedDevice;
        } catch (Exception e) {
            System.err.println("Error registering device: " + e.getMessage());
            return null;
        }
    }

    /**
     * Removes a device from the system.
     */
    public boolean unregisterDevice(int deviceId) {
        try {
            boolean deleted = deviceDAO.delete(deviceId);
            if (deleted) {
                System.out.println("Device removed: " + deviceId);
            }
            return deleted;
        } catch (Exception e) {
            System.err.println("Error unregistering device: " + e.getMessage());
            return false;
        }
    }

    /**
     * Simulates device discovery.
     */
    public Device discoverDevice(String identifier) {
        // Mock implementation for demo purposes
        System.out.println("Device discovered: " + identifier);
        
        // Create a mock Sensor
        Sensor mockDevice = new Sensor();
        mockDevice.setName("Discovered Device - " + identifier);
        mockDevice.setModel("MockModel-X");
        mockDevice.setDeviceType(DeviceType.SENSOR);
        mockDevice.setLocation("Unknown");
        mockDevice.setStatus(DeviceStatus.ONLINE);
        
        return mockDevice;
    }

    /**
     * Validates device data before registration.
     */
    public boolean validateDevice(Device device) {
        if (device == null) return false;
        if (device.getName() == null || device.getName().trim().isEmpty()) return false;
        if (device.getDeviceType() == null) return false;
        return true;
    }

    /**
     * Retrieves all devices for a specific home.
     */
    public List<Device> getDevicesByHome(int homeId) {
        try {
            return deviceDAO.findByHomeId(homeId);
        } catch (Exception e) {
            System.err.println("Error fetching devices: " + e.getMessage());
            return null;
        }
    }
}