package com.safenest.dao.impl;

import com.safenest.dao.ScheduleDAO;
import com.safenest.model.Schedule; // Ensure this class exists
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAOImpl implements ScheduleDAO {

    @Override
    public Schedule create(Schedule schedule) {
        String sql = "INSERT INTO Schedules (home_id, action, scheduled_time, recurrence, is_active) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, schedule.getHomeId());
            ps.setString(2, schedule.getAction());
            ps.setTime(3, schedule.getScheduledTime());
            ps.setString(4, schedule.getRecurrence());
            ps.setBoolean(5, schedule.isActive());
            
            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) schedule.setScheduleId(rs.getInt(1));
                }
            }
            return schedule;
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }

    @Override
    public Schedule findById(int scheduleId) {
        String sql = "SELECT * FROM Schedules WHERE schedule_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToSchedule(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Schedule> findByHomeId(int homeId) {
        List<Schedule> list = new ArrayList<>();
        String sql = "SELECT * FROM Schedules WHERE home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, homeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToSchedule(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public boolean update(Schedule schedule) {
        String sql = "UPDATE Schedules SET action=?, scheduled_time=?, recurrence=?, is_active=? WHERE schedule_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schedule.getAction());
            ps.setTime(2, schedule.getScheduledTime());
            ps.setString(3, schedule.getRecurrence());
            ps.setBoolean(4, schedule.isActive());
            ps.setInt(5, schedule.getScheduleId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(int scheduleId) {
        String sql = "DELETE FROM Schedules WHERE schedule_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Schedule mapRowToSchedule(ResultSet rs) throws SQLException {
        Schedule s = new Schedule();
        s.setScheduleId(rs.getInt("schedule_id"));
        s.setHomeId(rs.getInt("home_id"));
        s.setAction(rs.getString("action"));
        s.setScheduledTime(rs.getTime("scheduled_time"));
        s.setRecurrence(rs.getString("recurrence"));
        s.setActive(rs.getBoolean("is_active"));
        return s;
    }
}