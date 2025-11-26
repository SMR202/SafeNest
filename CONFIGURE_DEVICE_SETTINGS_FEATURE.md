# Configure Device Settings Feature

## Overview

The Configure Device Settings feature allows users to customize device-specific parameters for both cameras and sensors. This feature includes validation, offline device handling, configuration logging, and real-time database updates.

## Implementation Details

### 1. User Interface

-   **Location**: Device cards in the Devices page
-   **Button**: "Configure Settings" button added to each device card
-   **Dialogs**: Separate dialogs for Camera and Sensor configuration

### 2. Camera Settings Dialog

**Configurable Parameters:**

-   **Resolution**: 720p, 1080p, 4K, 8K
-   **Recording Mode**: Continuous, Motion Detection, Scheduled

**UI Components:**

-   ComboBox for Resolution selection
-   ComboBox for Recording Mode selection
-   Pre-populated with current values from database

**Validation:**

-   Resolution field is required
-   Shows error alert if validation fails

### 3. Sensor Settings Dialog

**Configurable Parameters:**

-   **Sensitivity**: 0-100 (integer slider)
-   **Threshold**: 0.0+ (decimal spinner)

**UI Components:**

-   Slider with tick marks for Sensitivity (0-100)
-   Real-time value display next to slider
-   Spinner for Threshold (step: 0.1)
-   Pre-populated with current values from database

**Validation:**

-   Sensitivity must be between 0-100
-   Threshold must be positive
-   Shows error alert if validation fails

### 4. Offline Device Handling

**Behavior:**

-   If device status is "offline", shows warning dialog
-   Message: "Settings will be queued and applied when the device comes online"
-   Prevents configuration of offline devices
-   Future enhancement: Queue changes for later application

**Test Devices:**

-   Device ID 4 (Garage Cam) - OFFLINE status
-   Can be used to test offline behavior

### 5. Database Integration

**Camera Updates:**

-   Updates `Cameras` table: `resolution`, `recording_mode`
-   Updates `Devices` table: `name`, `model`, `status`, `location`, `last_seen`
-   Uses `CameraDAO.update()` with transaction rollback on failure

**Sensor Updates:**

-   Updates `Sensors` table: `sensor_type`, `sensitivity`, `threshold`
-   Updates `Devices` table: `name`, `model`, `status`, `location`, `last_seen`
-   Uses `SensorDAO.update()` with transaction rollback on failure

### 6. Configuration Change Logging

**Event Logging:**

-   Creates new event in `Events` table
-   Event Type: `CONFIG_CHANGE` (new enum value)
-   Severity: `LOW`
-   Result field contains details: "[Device Type] settings updated: [Details]"
-   Timestamp: Current system time
-   Device ID: Linked to configured device

**Example Log Entry:**

```
Event Type: CONFIG_CHANGE
Severity: LOW
Device ID: 5
Result: Camera settings updated: Resolution: 4K, Mode: Motion Detection
Timestamp: 2024-01-15 10:30:45
```

### 7. Success Confirmation

**After Successful Update:**

-   Shows information alert
-   Title: "Settings Updated"
-   Header: "Camera/Sensor settings saved successfully"
-   Content: "The new settings have been applied to [Device Name]"

**On Error:**

-   Shows error alert with specific error message
-   Allows user to retry

## Code Changes

### Files Modified:

1. **DevicesController.java**

    - Added `handleConfigureDevice(Device device)` method
    - Added `showCameraSettingsDialog(Camera, Device)` method
    - Added `showSensorSettingsDialog(Sensor, Device)` method
    - Added `logConfigurationChange(int, String, String)` method
    - Modified device card creation to include "Configure Settings" button
    - Fixed Optional.isEmpty() → !isPresent() for Java 11 compatibility

2. **EventType.java (enum)**
    - Added `CONFIG_CHANGE` enum value

### No New Files Created:

-   Uses existing DAOs (CameraDAO, SensorDAO, EventDAO)
-   Uses existing models (Camera, Sensor, Event)

## Testing Scenarios

### Test Case 1: Configure Camera (Online)

1. Navigate to Devices page
2. Click "Configure Settings" on Front Door Camera (device_id: 5)
3. Change Resolution to "4K"
4. Change Recording Mode to "Motion Detection"
5. Click OK
6. **Expected**: Success dialog, settings saved to database, event logged

### Test Case 2: Configure Sensor (Online)

1. Navigate to Devices page
2. Click "Configure Settings" on kitchen window (device_id: 8)
3. Change Sensitivity to 85
4. Change Threshold to 1.5
5. Click OK
6. **Expected**: Success dialog, settings saved to database, event logged

### Test Case 3: Configure Offline Device

1. Navigate to Devices page
2. Click "Configure Settings" on Garage Cam (device_id: 4, OFFLINE)
3. **Expected**: Warning dialog saying device is offline, no settings dialog shown

### Test Case 4: Validation - Invalid Sensitivity

1. Configure a sensor
2. Try to manually enter sensitivity > 100
3. **Expected**: Slider prevents values outside 0-100 range

### Test Case 5: Validation - Negative Threshold

1. Configure a sensor
2. Try to enter threshold < 0 (e.g., -1.0)
3. **Expected**: Spinner allows entry but validation shows error on OK

### Test Case 6: Cancel Configuration

1. Click "Configure Settings" on any device
2. Make changes
3. Click Cancel
4. **Expected**: No changes saved, dialog closes

## Database Queries to Verify

### Check Camera Settings:

```sql
SELECT d.device_id, d.name, c.resolution, c.recording_mode
FROM Devices d
JOIN Cameras c ON d.device_id = c.device_id
WHERE d.device_id = 5;
```

### Check Sensor Settings:

```sql
SELECT d.device_id, d.name, s.sensitivity, s.threshold
FROM Devices d
JOIN Sensors s ON d.device_id = s.device_id
WHERE d.device_id = 8;
```

### Check Configuration Change Logs:

```sql
SELECT event_id, device_id, event_type, severity, result, timestamp
FROM Events
WHERE event_type = 'CONFIG_CHANGE'
ORDER BY timestamp DESC;
```

## Current Device Inventory

### Cameras:

-   Device ID 4: Garage Cam (OFFLINE) - 1080p, Continuous
-   Device ID 5: Front Door Camera (ONLINE) - 1080p, Continuous
-   Device ID 9: garage cam (ONLINE) - 8K, Continuous

### Sensors:

-   Device ID 7: Front Door (ONLINE) - Door, Sensitivity: 50, Threshold: 2.0
-   Device ID 8: kitchen window (ONLINE) - Window, Sensitivity: 76, Threshold: 0.0

## Future Enhancements

1. **Configuration Queue for Offline Devices**

    - Create `ConfigurationQueue` table
    - Store pending changes
    - Apply automatically when device comes online
    - Show pending changes indicator in UI

2. **Configuration History**

    - Track all configuration changes per device
    - Show "View History" button
    - Display timeline of changes

3. **Bulk Configuration**

    - Configure multiple devices at once
    - Apply same settings to all cameras/sensors

4. **Advanced Camera Settings**

    - Night vision mode
    - Motion detection zones
    - Video quality/bitrate
    - Frame rate

5. **Advanced Sensor Settings**
    - Trigger delay
    - Reset interval
    - Alert threshold vs. log threshold

## Notes

-   All database operations run in background threads (Task<>)
-   UI updates use Platform.runLater() for thread safety
-   Transactions ensure data consistency (rollback on error)
-   Event logging happens asynchronously to avoid blocking UI
