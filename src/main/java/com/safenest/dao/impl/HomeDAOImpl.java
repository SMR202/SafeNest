package com.safenest.dao.impl;

import com.safenest.dao.HomeDAO;
import com.safenest.model.Home;
import com.safenest.model.enums.SystemMode;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HomeDAOImpl implements HomeDAO {

    @Override
    public Home create(Home home) {
        String sql = "INSERT INTO Homes (user_id, address, system_mode, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, home.getUserId());
            ps.setString(2, home.getAddress());
            ps.setString(3, home.getSystemMode().name());
            
            Timestamp now = new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(4, now);

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        home.setHomeId(rs.getInt(1));
                        home.setCreatedAt(now);
                    }
                }
            }
            return home;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Home findById(int homeId) {
        String sql = "SELECT * FROM Homes WHERE home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, homeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToHome(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Home> findByUserId(int userId) {
        List<Home> homes = new ArrayList<>();
        String sql = "SELECT * FROM Homes WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    homes.add(mapRowToHome(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return homes;
    }

    @Override
    public boolean update(Home home) {
        String sql = "UPDATE Homes SET address=?, system_mode=? WHERE home_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, home.getAddress());
            ps.setString(2, home.getSystemMode().name());
            ps.setInt(3, home.getHomeId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int homeId) {
        String sql = "DELETE FROM Homes WHERE home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, homeId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Home mapRowToHome(ResultSet rs) throws SQLException {
        Home home = new Home();
        home.setHomeId(rs.getInt("home_id"));
        home.setUserId(rs.getInt("user_id"));
        home.setAddress(rs.getString("address"));
        home.setSystemMode(SystemMode.valueOf(rs.getString("system_mode")));
        home.setCreatedAt(rs.getTimestamp("created_at"));
        return home;
    }
}