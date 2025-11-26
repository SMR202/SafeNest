package com.safenest.dao.impl;

import com.safenest.dao.ZoneDAO;
import com.safenest.model.Zone;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ZoneDAOImpl implements ZoneDAO {

    @Override
    public Zone create(Zone zone) {
        String sql = "INSERT INTO Zones (home_id, name, description) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, zone.getHomeId());
            ps.setString(2, zone.getName());
            ps.setString(3, zone.getDescription());
            
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) zone.setZoneId(rs.getInt(1));
                }
            }
            return zone;
        } catch (SQLException e) { e.printStackTrace(); return null; }
    }

    @Override
    public Zone findById(int zoneId) {
        String sql = "SELECT * FROM Zones WHERE zone_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, zoneId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToZone(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Zone> findByHomeId(int homeId) {
        List<Zone> list = new ArrayList<>();
        String sql = "SELECT * FROM Zones WHERE home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, homeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToZone(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public boolean update(Zone zone) {
        String sql = "UPDATE Zones SET name=?, description=? WHERE zone_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, zone.getName());
            ps.setString(2, zone.getDescription());
            ps.setInt(3, zone.getZoneId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(int zoneId) {
        String sql = "DELETE FROM Zones WHERE zone_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, zoneId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Zone mapRowToZone(ResultSet rs) throws SQLException {
        Zone z = new Zone();
        z.setZoneId(rs.getInt("zone_id"));
        z.setHomeId(rs.getInt("home_id"));
        z.setName(rs.getString("name"));
        z.setDescription(rs.getString("description"));
        return z;
    }
}