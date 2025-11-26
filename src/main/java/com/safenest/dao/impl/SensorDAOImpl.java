package com.safenest.dao.impl;

import com.safenest.dao.SensorDAO;
import com.safenest.model.Sensor;
import com.safenest.model.enums.DeviceStatus;
import com.safenest.model.enums.DeviceType;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SensorDAOImpl implements SensorDAO {

    @Override
    public Sensor create(Sensor sensor) {
        Connection conn = null;
        PreparedStatement psDevice = null;
        PreparedStatement psSensor = null;
        ResultSet rs = null;

        String sqlDevice = "INSERT INTO Devices (home_id, zone_id, device_type, name, model, status, location, enrolled_at, last_seen) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlSensor = "INSERT INTO Sensors (device_id, sensor_type, sensitivity, threshold) VALUES (?, ?, ?, ?)";

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Insert into Devices Table
            psDevice = conn.prepareStatement(sqlDevice, Statement.RETURN_GENERATED_KEYS);
            psDevice.setInt(1, sensor.getHomeId());
            if (sensor.getZoneId() != null) psDevice.setInt(2, sensor.getZoneId());
            else psDevice.setNull(2, Types.INTEGER);
            psDevice.setString(3, DeviceType.SENSOR.name());
            psDevice.setString(4, sensor.getName());
            psDevice.setString(5, sensor.getModel());
            psDevice.setString(6, sensor.getStatus().name());
            psDevice.setString(7, sensor.getLocation());
            Timestamp now = new Timestamp(System.currentTimeMillis());
            psDevice.setTimestamp(8, now);
            psDevice.setTimestamp(9, now);

            psDevice.executeUpdate();
            rs = psDevice.getGeneratedKeys();
            int deviceId = 0;
            if (rs.next()) {
                deviceId = rs.getInt(1);
                sensor.setDeviceId(deviceId);
                sensor.setEnrolledAt(now);
                sensor.setLastSeen(now);
            }

            // 2. Insert into Sensors Table
            psSensor = conn.prepareStatement(sqlSensor, Statement.RETURN_GENERATED_KEYS);
            psSensor.setInt(1, deviceId);
            psSensor.setString(2, sensor.getSensorType());
            psSensor.setInt(3, sensor.getSensitivity());
            psSensor.setFloat(4, sensor.getThreshold());

            psSensor.executeUpdate();
            rs.close();
            rs = psSensor.getGeneratedKeys();
            if (rs.next()) {
                sensor.setSensorId(rs.getInt(1));
            }

            conn.commit(); // Commit Transaction
            return sensor;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return null;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (psSensor != null) psSensor.close(); } catch (Exception e) {}
            try { if (psDevice != null) psDevice.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    @Override
    public Sensor findByDeviceId(int deviceId) {
        // Join Devices and Sensors tables to get full object
        String sql = "SELECT d.*, s.sensor_id, s.sensor_type, s.sensitivity, s.threshold " +
                     "FROM Devices d JOIN Sensors s ON d.device_id = s.device_id " +
                     "WHERE d.device_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToSensor(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public Sensor findById(int sensorId) {
        String sql = "SELECT d.*, s.sensor_id, s.sensor_type, s.sensitivity, s.threshold " +
                     "FROM Devices d JOIN Sensors s ON d.device_id = s.device_id " +
                     "WHERE s.sensor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sensorId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToSensor(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Sensor> findByHomeId(int homeId) {
        List<Sensor> list = new ArrayList<>();
        String sql = "SELECT d.*, s.sensor_id, s.sensor_type, s.sensitivity, s.threshold " +
                     "FROM Devices d JOIN Sensors s ON d.device_id = s.device_id " +
                     "WHERE d.home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, homeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToSensor(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public boolean update(Sensor sensor) {
        // Updates split across two tables
        String sqlDevice = "UPDATE Devices SET name=?, model=?, status=?, location=?, last_seen=? WHERE device_id=?";
        String sqlSensor = "UPDATE Sensors SET sensor_type=?, sensitivity=?, threshold=? WHERE sensor_id=?";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psD = conn.prepareStatement(sqlDevice)) {
                psD.setString(1, sensor.getName());
                psD.setString(2, sensor.getModel());
                psD.setString(3, sensor.getStatus().name());
                psD.setString(4, sensor.getLocation());
                psD.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
                psD.setInt(6, sensor.getDeviceId());
                psD.executeUpdate();
            }

            try (PreparedStatement psS = conn.prepareStatement(sqlSensor)) {
                psS.setString(1, sensor.getSensorType());
                psS.setInt(2, sensor.getSensitivity());
                psS.setFloat(3, sensor.getThreshold());
                psS.setInt(4, sensor.getSensorId());
                psS.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) conn.close(); } catch (SQLException e) {}
        }
    }

    private Sensor mapRowToSensor(ResultSet rs) throws SQLException {
        Sensor s = new Sensor();
        // Base Device fields
        s.setDeviceId(rs.getInt("device_id"));
        s.setHomeId(rs.getInt("home_id"));
        s.setZoneId(rs.getInt("zone_id"));
        if (rs.wasNull()) s.setZoneId(null);
        s.setDeviceType(DeviceType.valueOf(rs.getString("device_type")));
        s.setName(rs.getString("name"));
        s.setModel(rs.getString("model"));
        s.setStatus(DeviceStatus.valueOf(rs.getString("status")));
        s.setLocation(rs.getString("location"));
        s.setEnrolledAt(rs.getTimestamp("enrolled_at"));
        s.setLastSeen(rs.getTimestamp("last_seen"));
        
        // Specific Sensor fields
        s.setSensorId(rs.getInt("sensor_id"));
        s.setSensorType(rs.getString("sensor_type"));
        s.setSensitivity(rs.getInt("sensitivity"));
        s.setThreshold(rs.getFloat("threshold"));
        return s;
    }
}