package com.example.mappers;

import com.example.model.AlertItem;
import com.safenest.model.Alert;
import com.safenest.model.Event;
import com.safenest.model.enums.Severity;

import java.time.LocalDateTime;

/**
 * Maps between frontend AlertItem and backend Alert/Event models.
 */
public class AlertMapper {

    /**
     * Converts backend Alert + Event to frontend AlertItem.
     * Alert contains status info, Event contains the actual incident details.
     */
    public static AlertItem toFrontendAlert(Alert alert, Event event, String deviceLocation) {
        if (alert == null || event == null)
            return null;

        String message = buildAlertMessage(event);
        String location = deviceLocation != null ? deviceLocation : "Unknown Location";
        String severity = mapSeverityToString(event.getSeverity());
        LocalDateTime timestamp = alert.getTimestamp().toLocalDateTime();

        return new AlertItem(message, location, severity, timestamp);
    }

    /**
     * Builds a human-readable alert message from Event.
     */
    private static String buildAlertMessage(Event event) {
        String eventType = event.getEventType() != null
                ? event.getEventType().toString().replace("_", " ").toLowerCase()
                : "event";

        String result = event.getResult() != null ? event.getResult() : "";

        return capitalize(eventType) + (result.isEmpty() ? "" : " - " + result);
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
     * Maps frontend severity string to backend Severity enum.
     */
    public static Severity mapStringToSeverity(String severity) {
        if (severity == null)
            return Severity.MEDIUM;
        switch (severity.toLowerCase()) {
            case "high":
                return Severity.HIGH;
            case "low":
                return Severity.LOW;
            case "medium":
            default:
                return Severity.MEDIUM;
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
