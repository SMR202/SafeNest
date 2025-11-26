package com.safenest.dao.impl;

import com.safenest.dao.CameraDAO;
import com.safenest.model.Camera;
import com.safenest.model.enums.DeviceStatus;
import com.safenest.model.enums.DeviceType;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CameraDAOImpl implements CameraDAO {

    @Override
    public Camera create(Camera camera) {
        Connection conn = null;
        PreparedStatement psDevice = null;
        PreparedStatement psCamera = null;
        ResultSet rs = null;

        String sqlDevice = "INSERT INTO Devices (home_id, zone_id, device_type, name, model, status, location, enrolled_at, last_seen) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlCamera = "INSERT INTO Cameras (device_id, resolution, recording_mode) VALUES (?, ?, ?)";

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Devices Table
            psDevice = conn.prepareStatement(sqlDevice, Statement.RETURN_GENERATED_KEYS);
            psDevice.setInt(1, camera.getHomeId());
            if (camera.getZoneId() != null) psDevice.setInt(2, camera.getZoneId());
            else psDevice.setNull(2, Types.INTEGER);
            psDevice.setString(3, DeviceType.CAMERA.name());
            psDevice.setString(4, camera.getName());
            psDevice.setString(5, camera.getModel());
            psDevice.setString(6, camera.getStatus().name());
            psDevice.setString(7, camera.getLocation());
            Timestamp now = new Timestamp(System.currentTimeMillis());
            psDevice.setTimestamp(8, now);
            psDevice.setTimestamp(9, now);

            psDevice.executeUpdate();
            rs = psDevice.getGeneratedKeys();
            int deviceId = 0;
            if (rs.next()) {
                deviceId = rs.getInt(1);
                camera.setDeviceId(deviceId);
                camera.setEnrolledAt(now);
                camera.setLastSeen(now);
            }

            // 2. Cameras Table
            psCamera = conn.prepareStatement(sqlCamera, Statement.RETURN_GENERATED_KEYS);
            psCamera.setInt(1, deviceId);
            psCamera.setString(2, camera.getResolution());
            psCamera.setString(3, camera.getRecordingMode());

            psCamera.executeUpdate();
            rs.close();
            rs = psCamera.getGeneratedKeys();
            if (rs.next()) {
                camera.setCameraId(rs.getInt(1));
            }

            conn.commit();
            return camera;

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return null;
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (psCamera != null) psCamera.close(); } catch (Exception e) {}
            try { if (psDevice != null) psDevice.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    @Override
    public Camera findById(int cameraId) {
        String sql = "SELECT d.*, c.camera_id, c.resolution, c.recording_mode " +
                     "FROM Devices d JOIN Cameras c ON d.device_id = c.device_id " +
                     "WHERE c.camera_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cameraId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToCamera(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public Camera findByDeviceId(int deviceId) {
        String sql = "SELECT d.*, c.camera_id, c.resolution, c.recording_mode " +
                     "FROM Devices d JOIN Cameras c ON d.device_id = c.device_id " +
                     "WHERE d.device_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToCamera(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    @Override
    public List<Camera> findByHomeId(int homeId) {
        List<Camera> list = new ArrayList<>();
        String sql = "SELECT d.*, c.camera_id, c.resolution, c.recording_mode " +
                     "FROM Devices d JOIN Cameras c ON d.device_id = c.device_id " +
                     "WHERE d.home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, homeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRowToCamera(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public boolean update(Camera camera) {
        String sqlDevice = "UPDATE Devices SET name=?, model=?, status=?, location=?, last_seen=? WHERE device_id=?";
        String sqlCamera = "UPDATE Cameras SET resolution=?, recording_mode=? WHERE camera_id=?";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psD = conn.prepareStatement(sqlDevice)) {
                psD.setString(1, camera.getName());
                psD.setString(2, camera.getModel());
                psD.setString(3, camera.getStatus().name());
                psD.setString(4, camera.getLocation());
                psD.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
                psD.setInt(6, camera.getDeviceId());
                psD.executeUpdate();
            }

            try (PreparedStatement psC = conn.prepareStatement(sqlCamera)) {
                psC.setString(1, camera.getResolution());
                psC.setString(2, camera.getRecordingMode());
                psC.setInt(3, camera.getCameraId());
                psC.executeUpdate();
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

    private Camera mapRowToCamera(ResultSet rs) throws SQLException {
        Camera c = new Camera();
        c.setDeviceId(rs.getInt("device_id"));
        c.setHomeId(rs.getInt("home_id"));
        c.setZoneId(rs.getInt("zone_id"));
        if (rs.wasNull()) c.setZoneId(null);
        c.setDeviceType(DeviceType.valueOf(rs.getString("device_type")));
        c.setName(rs.getString("name"));
        c.setModel(rs.getString("model"));
        c.setStatus(DeviceStatus.valueOf(rs.getString("status")));
        c.setLocation(rs.getString("location"));
        c.setEnrolledAt(rs.getTimestamp("enrolled_at"));
        c.setLastSeen(rs.getTimestamp("last_seen"));
        
        c.setCameraId(rs.getInt("camera_id"));
        c.setResolution(rs.getString("resolution"));
        c.setRecordingMode(rs.getString("recording_mode"));
        return c;
    }
}