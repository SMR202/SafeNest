package com.safenest.dao.impl;

import com.safenest.dao.EventDAO;
import com.safenest.model.Event;
import com.safenest.model.enums.EventType;
import com.safenest.model.enums.Severity;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventDAOImpl implements EventDAO {

    @Override
    public Event create(Event event) {
        String sql = "INSERT INTO Events (device_id, event_type, severity, result, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, event.getDeviceId());
            ps.setString(2, event.getEventType().name());
            ps.setString(3, event.getSeverity().name());
            ps.setString(4, event.getResult());
            
            Timestamp now = new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(5, now);

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        event.setEventId(rs.getInt(1));
                        event.setTimestamp(now);
                    }
                }
            }
            return event;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Event findById(int eventId) {
        String sql = "SELECT * FROM Events WHERE event_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToEvent(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Event> findByDeviceId(int deviceId) {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM Events WHERE device_id = ? ORDER BY timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapRowToEvent(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    @Override
    public List<Event> findAll() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM Events ORDER BY timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                events.add(mapRowToEvent(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    private Event mapRowToEvent(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setEventId(rs.getInt("event_id"));
        event.setDeviceId(rs.getInt("device_id"));
        event.setEventType(EventType.valueOf(rs.getString("event_type")));
        event.setSeverity(Severity.valueOf(rs.getString("severity")));
        event.setResult(rs.getString("result"));
        event.setTimestamp(rs.getTimestamp("timestamp"));
        return event;
    }
}