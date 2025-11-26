package com.example.mappers;

import com.example.model.HistoryEvent;
import com.safenest.model.Event;
import com.safenest.model.enums.EventType;
import com.safenest.model.enums.Severity;

import java.time.LocalDateTime;

/**
 * Maps between frontend HistoryEvent and backend Event model.
 */
public class HistoryEventMapper {

    /**
     * Converts backend Event to frontend HistoryEvent.
     */
    public static HistoryEvent toFrontendHistoryEvent(Event event, String userName, String deviceName,
            String location) {
        if (event == null)
            return null;

        String id = String.valueOf(event.getEventId());
        String type = mapEventTypeToString(event.getEventType());
        String message = buildEventMessage(event);
        String eventLocation = location != null ? location : "Unknown Location";
        String severity = mapSeverityToString(event.getSeverity());
        LocalDateTime timestamp = event.getTimestamp().toLocalDateTime();
        String user = userName != null ? userName : "System";
        String device = deviceName != null ? deviceName : "Unknown Device";

        return new HistoryEvent(id, type, message, eventLocation, severity, timestamp, user, device);
    }

    /**
     * Builds a human-readable event message.
     */
    private static String buildEventMessage(Event event) {
        String eventType = event.getEventType() != null
                ? event.getEventType().toString().replace("_", " ").toLowerCase()
                : "event";

        String result = event.getResult() != null ? event.getResult() : "";

        return capitalize(eventType) + (result.isEmpty() ? " detected" : " - " + result);
    }

    /**
     * Maps backend EventType enum to frontend string.
     */
    private static String mapEventTypeToString(EventType eventType) {
        if (eventType == null)
            return "event";
        switch (eventType) {
            case MOTION:
                return "motion";
            case DOOR_OPEN:
                return "door";
            case WINDOW_BREACH:
                return "window";
            case SYSTEM_ARM:
                return "system";
            case SYSTEM_DISARM:
                return "system";
            default:
                return "event";
        }
    }

    /**
     * Maps backend Severity enum to frontend string.
     */
    private static String mapSeverityToString(Severity severity) {
        if (severity == null)
            return "medium";
        switch (severity) {
            case HIGH:
                return "high";
            case MEDIUM:
                return "medium";
            case LOW:
                return "low";
            default:
                return "medium";
        }
    }

    /**
     * Capitalizes the first letter of a string.
     */
    private static String capitalize(String str) {
        if (str == null || str.isEmpty())
            return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
