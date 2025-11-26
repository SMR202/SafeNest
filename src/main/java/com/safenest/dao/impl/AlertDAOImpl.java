package com.safenest.dao.impl;

import com.safenest.dao.AlertDAO;
import com.safenest.model.Alert;
import com.safenest.model.enums.AlertStatus;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertDAOImpl implements AlertDAO {

    @Override
    public Alert create(Alert alert) {
        String sql = "INSERT INTO Alerts (event_id, alert_type, status, escalated, timestamp) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, alert.getEventId());
            ps.setString(2, alert.getAlertType());
            ps.setString(3, alert.getStatus().name());
            ps.setBoolean(4, alert.isEscalated());
            
            Timestamp now = new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(5, now);

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        alert.setAlertId(rs.getInt(1));
                        alert.setTimestamp(now);
                    }
                }
            }
            return alert;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Alert findById(int alertId) {
        String sql = "SELECT * FROM Alerts WHERE alert_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, alertId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToAlert(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Alert> findByStatus(AlertStatus status) {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM Alerts WHERE status = ? ORDER BY timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alerts.add(mapRowToAlert(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return alerts;
    }

    @Override
    public boolean updateStatus(int alertId, AlertStatus status) {
        String sql = "UPDATE Alerts SET status = ?, response_time = ? WHERE alert_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            // Set response time if status is changing to RESOLVED or ACKNOWLEDGED
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setInt(3, alertId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Alert> findAll() {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM Alerts ORDER BY timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                alerts.add(mapRowToAlert(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return alerts;
    }

    private Alert mapRowToAlert(ResultSet rs) throws SQLException {
        Alert alert = new Alert();
        alert.setAlertId(rs.getInt("alert_id"));
        alert.setEventId(rs.getInt("event_id"));
        alert.setAlertType(rs.getString("alert_type"));
        alert.setStatus(AlertStatus.valueOf(rs.getString("status")));
        alert.setEscalated(rs.getBoolean("escalated"));
        alert.setTimestamp(rs.getTimestamp("timestamp"));
        alert.setResponseTime(rs.getTimestamp("response_time"));
        return alert;
    }
}