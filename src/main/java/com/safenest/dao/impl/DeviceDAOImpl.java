package com.safenest.dao.impl;

import com.safenest.dao.DeviceDAO;
import com.safenest.model.Camera;
import com.safenest.model.Device;
import com.safenest.model.Sensor;
import com.safenest.model.enums.DeviceStatus;
import com.safenest.model.enums.DeviceType;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeviceDAOImpl implements DeviceDAO {

    @Override
    public Device create(Device device) {
        String sql = "INSERT INTO Devices (home_id, zone_id, device_type, name, model, status, location, enrolled_at, last_seen) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, device.getHomeId());
            if (device.getZoneId() != null) {
                ps.setInt(2, device.getZoneId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, device.getDeviceType().name());
            ps.setString(4, device.getName());
            ps.setString(5, device.getModel());
            ps.setString(6, device.getStatus().name());
            ps.setString(7, device.getLocation());

            Timestamp now = new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(8, now);
            ps.setTimestamp(9, now);

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        device.setDeviceId(rs.getInt(1));
                        device.setEnrolledAt(now);
                        device.setLastSeen(now);
                    }
                }
            }
            return device;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Device findById(int deviceId) {
        String sql = "SELECT * FROM Devices WHERE device_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToDevice(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Device> findByHomeId(int homeId) {
        List<Device> devices = new ArrayList<>();
        String sql = "SELECT * FROM Devices WHERE home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, homeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    devices.add(mapRowToDevice(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return devices;
    }

    @Override
    public boolean update(Device device) {
        String sql = "UPDATE Devices SET name=?, model=?, status=?, location=?, last_seen=? WHERE device_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, device.getName());
            ps.setString(2, device.getModel());
            ps.setString(3, device.getStatus().name());
            ps.setString(4, device.getLocation());
            ps.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            ps.setInt(6, device.getDeviceId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int deviceId) {
        String sql = "DELETE FROM Devices WHERE device_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deviceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Helper to instantiate the correct subclass based on Type
    private Device mapRowToDevice(ResultSet rs) throws SQLException {
        String typeStr = rs.getString("device_type");
        DeviceType type = DeviceType.valueOf(typeStr);
        
        Device device;
        if (type == DeviceType.CAMERA) {
            device = new Camera();
        } else {
            // SENSOR or ALARM
            device = new Sensor();
        }

        device.setDeviceId(rs.getInt("device_id"));
        device.setHomeId(rs.getInt("home_id"));
        
        int zoneId = rs.getInt("zone_id");
        if (!rs.wasNull()) {
            device.setZoneId(zoneId);
        }

        device.setDeviceType(type);
        device.setName(rs.getString("name"));
        device.setModel(rs.getString("model"));
        device.setStatus(DeviceStatus.valueOf(rs.getString("status")));
        device.setLocation(rs.getString("location"));
        device.setEnrolledAt(rs.getTimestamp("enrolled_at"));
        device.setLastSeen(rs.getTimestamp("last_seen"));
        
        return device;
    }
}