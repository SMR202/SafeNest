package com.safenest.dao.impl;

import com.safenest.dao.TestLogDAO;
import com.safenest.model.TestLog;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestLogDAOImpl implements TestLogDAO {

    @Override
    public TestLog create(TestLog testLog) {
        String sql = "INSERT INTO TestLogs (device_id, test_type, test_result, details, tested_by) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, testLog.getDeviceId());
            stmt.setString(2, testLog.getTestType());
            stmt.setString(3, testLog.getTestResult());
            stmt.setString(4, testLog.getDetails());
            stmt.setInt(5, testLog.getTestedBy());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        testLog.setTestId(rs.getInt(1));
                        return testLog;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public TestLog findById(int testId) {
        String sql = "SELECT * FROM TestLogs WHERE test_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, testId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTestLog(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<TestLog> findAll() {
        String sql = "SELECT * FROM TestLogs ORDER BY tested_at DESC";
        List<TestLog> testLogs = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                testLogs.add(mapResultSetToTestLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return testLogs;
    }

    @Override
    public List<TestLog> findByDeviceId(int deviceId) {
        String sql = "SELECT * FROM TestLogs WHERE device_id = ? ORDER BY tested_at DESC";
        List<TestLog> testLogs = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, deviceId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                testLogs.add(mapResultSetToTestLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return testLogs;
    }

    @Override
    public List<TestLog> findByUserId(int userId) {
        String sql = "SELECT * FROM TestLogs WHERE tested_by = ? ORDER BY tested_at DESC";
        List<TestLog> testLogs = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                testLogs.add(mapResultSetToTestLog(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return testLogs;
    }

    @Override
    public boolean update(TestLog testLog) {
        String sql = "UPDATE TestLogs SET device_id = ?, test_type = ?, test_result = ?, details = ?, tested_by = ? WHERE test_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, testLog.getDeviceId());
            stmt.setString(2, testLog.getTestType());
            stmt.setString(3, testLog.getTestResult());
            stmt.setString(4, testLog.getDetails());
            stmt.setInt(5, testLog.getTestedBy());
            stmt.setInt(6, testLog.getTestId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean delete(int testId) {
        String sql = "DELETE FROM TestLogs WHERE test_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, testId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private TestLog mapResultSetToTestLog(ResultSet rs) throws SQLException {
        TestLog testLog = new TestLog();
        testLog.setTestId(rs.getInt("test_id"));
        testLog.setDeviceId(rs.getInt("device_id"));
        testLog.setTestType(rs.getString("test_type"));
        testLog.setTestResult(rs.getString("test_result"));
        testLog.setDetails(rs.getString("details"));
        testLog.setTestedBy(rs.getInt("tested_by"));
        testLog.setTestedAt(rs.getTimestamp("tested_at"));
        return testLog;
    }
}
