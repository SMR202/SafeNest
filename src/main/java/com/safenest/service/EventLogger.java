package com.safenest.service;

import com.safenest.dao.impl.EventDAOImpl;
import com.safenest.model.Event;
import com.safenest.model.enums.EventType;
import com.safenest.model.enums.Severity;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

public class EventLogger {

    private EventDAOImpl eventDAO;

    public EventLogger() {
        this.eventDAO = new EventDAOImpl();
    }

    /**
     * Logs a standard system event to the database.
     */
    public void logEvent(Event event) {
        try {
            event.setTimestamp(new Timestamp(System.currentTimeMillis()));
            eventDAO.create(event);
            System.out.println("Event logged: " + event.getEventType());
        } catch (Exception e) {
            System.err.println("Error logging event: " + e.getMessage());
        }
    }

    /**
     * Logs an administrative or audit action.
     */
    public void logAudit(String action, int userId) {
        try {
            Event auditEvent = new Event();
            // Assuming System events might be linked to a generic device or null
            // For this implementation, we assume 0 or a specific ID represents system/audit
            auditEvent.setDeviceId(0); 
            // Mapping generic action to an EventType (using SYSTEM_ARM as a placeholder or needs new Enum)
            // For now, we assume SYSTEM_ARM context or similar, or result holds the "Action"
            auditEvent.setEventType(EventType.SYSTEM_ARM); 
            auditEvent.setSeverity(Severity.LOW);
            auditEvent.setResult("Audit: " + action + " by User " + userId);
            
            logEvent(auditEvent);
        } catch (Exception e) {
            System.err.println("Error logging audit: " + e.getMessage());
        }
    }

    /**
     * Retrieves event history (Mock filter for now).
     */
    public List<Event> getEventHistory(int homeId, Date fromDate, Date toDate) {
        System.out.println("Fetching events from " + fromDate + " to " + toDate);
        // In a real app, we would use a DAO method with date range and homeId filtering
        return eventDAO.findAll();
    }

    /**
     * Simulates exporting logs.
     */
    public String exportLogs(String format) {
        // For demo purposes
        String message = "Logs exported in " + format + " format";
        System.out.println(message);
        return message;
    }
}