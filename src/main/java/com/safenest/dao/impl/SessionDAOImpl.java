package com.safenest.dao.impl;

import com.safenest.dao.SessionDAO;
import com.safenest.model.Session;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SessionDAOImpl implements SessionDAO {

    @Override
    public Session create(Session session) {
        String sql = "INSERT INTO Sessions (user_id, login_time, ip_address, is_active) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, session.getUserId());
            
            // If loginTime is null, use current time
            Timestamp loginTime = (session.getLoginTime() != null) 
                                  ? session.getLoginTime() 
                                  : new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(2, loginTime);
            
            ps.setString(3, session.getIpAddress());
            ps.setBoolean(4, true); // New sessions are always active initially
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        session.setSessionId(rs.getInt(1));
                        session.setLoginTime(loginTime);
                        session.setActive(true);
                    }
                }
            }
            return session;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Session findById(int sessionId) {
        String sql = "SELECT * FROM Sessions WHERE session_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToSession(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Session> findByUserId(int userId) {
        List<Session> sessions = new ArrayList<>();
        String sql = "SELECT * FROM Sessions WHERE user_id = ? ORDER BY login_time DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) sessions.add(mapRowToSession(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return sessions;
    }

    @Override
    public Session findActiveSessionByUserId(int userId) {
        String sql = "SELECT * FROM Sessions WHERE user_id = ? AND is_active = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToSession(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public boolean logout(int sessionId) {
        String sql = "UPDATE Sessions SET logout_time = ?, is_active = 0 WHERE session_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            ps.setInt(2, sessionId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(int sessionId) {
        String sql = "DELETE FROM Sessions WHERE session_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Session mapRowToSession(ResultSet rs) throws SQLException {
        Session s = new Session();
        s.setSessionId(rs.getInt("session_id"));
        s.setUserId(rs.getInt("user_id"));
        s.setLoginTime(rs.getTimestamp("login_time"));
        s.setLogoutTime(rs.getTimestamp("logout_time"));
        s.setIpAddress(rs.getString("ip_address"));
        s.setActive(rs.getBoolean("is_active"));
        return s;
    }
}