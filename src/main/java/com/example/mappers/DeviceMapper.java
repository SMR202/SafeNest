package com.example.mappers;

import com.example.model.Device;
import com.safenest.model.Camera;
import com.safenest.model.Sensor;
import com.safenest.model.enums.DeviceStatus;
import com.safenest.model.enums.DeviceType;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Maps between frontend Device model (com.example.model.Device)
 * and backend Device hierarchy (com.safenest.model.Device/Sensor/Camera).
 */
public class DeviceMapper {

    /**
     * Converts backend Device (Sensor or Camera) to frontend Device.
     */
    public static Device toFrontendDevice(com.safenest.model.Device backendDevice) {
        if (backendDevice == null)
            return null;

        String id = String.valueOf(backendDevice.getDeviceId());
        String name = backendDevice.getName();
        String type = mapDeviceTypeToString(backendDevice.getDeviceType());
        String location = backendDevice.getLocation();
        String status = mapDeviceStatusToString(backendDevice.getStatus());
        boolean enabled = backendDevice.getStatus() == DeviceStatus.ONLINE;
        Integer battery = null; // Backend doesn't have battery field
        String lastActive = formatTimestamp(backendDevice.getLastSeen());

        return new Device(id, name, type, location, status, enabled, battery, lastActive);
    }

    /**
     * Converts frontend Device to backend Sensor or Camera.
     * Returns Sensor by default if type is not camera.
     */
    public static com.safenest.model.Device toBackendDevice(Device frontendDevice, int homeId) {
        if (frontendDevice == null)
            return null;

        String type = frontendDevice.getType().toLowerCase();

        if (type.equals("camera")) {
            Camera camera = new Camera();
            populateCommonFields(camera, frontendDevice, homeId);
            camera.setResolution("1080p"); // Default value
            camera.setRecordingMode("continuous"); // Default value
            return camera;
        } else {
            Sensor sensor = new Sensor();
            populateCommonFields(sensor, frontendDevice, homeId);
            sensor.setSensorType(type); // motion, door, window, etc.
            sensor.setSensitivity(50); // Default value
            sensor.setThreshold(0.5f); // Default value
            return sensor;
        }
    }

    /**
     * Populates common Device fields from frontend to backend.
     */
    private static void populateCommonFields(com.safenest.model.Device backendDevice,
            Device frontendDevice, int homeId) {
        try {
            backendDevice.setDeviceId(Integer.parseInt(frontendDevice.getId()));
        } catch (NumberFormatException e) {
            backendDevice.setDeviceId(0); // Will be auto-generated on insert
        }

        backendDevice.setHomeId(homeId);
        backendDevice.setName(frontendDevice.getName());
        backendDevice.setLocation(frontendDevice.getLocation());
        backendDevice.setStatus(mapStringToDeviceStatus(frontendDevice.getStatus()));
        backendDevice.setDeviceType(mapStringToDeviceType(frontendDevice.getType()));
        backendDevice.setModel("Unknown"); // Frontend doesn't have model
        backendDevice.setLastSeen(new java.sql.Timestamp(System.currentTimeMillis()));
        backendDevice.setEnrolledAt(new java.sql.Timestamp(System.currentTimeMillis()));
    }

    /**
     * Maps backend DeviceType enum to frontend string.
     */
    private static String mapDeviceTypeToString(DeviceType deviceType) {
        if (deviceType == null)
            return "unknown";
        switch (deviceType) {
            case CAMERA:
                return "camera";
            case SENSOR:
                return "motion";
            case ALARM:
                return "alarm";
            default:
                return "unknown";
        }
    }

    /**
     * Maps frontend type string to backend DeviceType enum.
     */
    private static DeviceType mapStringToDeviceType(String type) {
        if (type == null)
            return DeviceType.SENSOR;
        switch (type.toLowerCase()) {
            case "camera":
                return DeviceType.CAMERA;
            case "alarm":
                return DeviceType.ALARM;
            case "motion":
            case "door":
            case "window":
            default:
                return DeviceType.SENSOR;
        }
    }

    /**
     * Maps backend DeviceStatus enum to frontend string.
     */
    private static String mapDeviceStatusToString(DeviceStatus status) {
        if (status == null)
            return "offline";
        switch (status) {
            case ONLINE:
                return "online";
            case OFFLINE:
                return "offline";
            case MALFUNCTION:
                return "offline";
            default:
                return "offline";
        }
    }

    /**
     * Maps frontend status string to backend DeviceStatus enum.
     */
    private static DeviceStatus mapStringToDeviceStatus(String status) {
        if (status == null)
            return DeviceStatus.OFFLINE;
        switch (status.toLowerCase()) {
            case "online":
                return DeviceStatus.ONLINE;
            case "offline":
                return DeviceStatus.OFFLINE;
            default:
                return DeviceStatus.OFFLINE;
        }
    }

    /**
     * Formats java.sql.Timestamp to human-readable string.
     */
    private static String formatTimestamp(java.sql.Timestamp timestamp) {
        if (timestamp == null)
            return "Never";

        LocalDateTime dateTime = timestamp.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        LocalDateTime now = LocalDateTime.now();
        long minutesAgo = java.time.Duration.between(dateTime, now).toMinutes();

        if (minutesAgo < 1)
            return "Just now";
        if (minutesAgo < 60)
            return minutesAgo + " min ago";

        long hoursAgo = minutesAgo / 60;
        if (hoursAgo < 24)
            return hoursAgo + " hour" + (hoursAgo > 1 ? "s" : "") + " ago";

        long daysAgo = hoursAgo / 24;
        return daysAgo + " day" + (daysAgo > 1 ? "s" : "") + " ago";
    }
}
