package com.safenest.dao.impl;

import com.safenest.dao.NotificationChannelDAO;
import com.safenest.model.NotificationChannel;
import com.safenest.model.enums.ChannelType;
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationChannelDAOImpl implements NotificationChannelDAO {

    @Override
    public NotificationChannel create(NotificationChannel channel) {
        String sql = "INSERT INTO NotificationChannels (user_id, channel_type, recipient, is_enabled) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, channel.getUserId());
            ps.setString(2, channel.getChannelType().name());
            ps.setString(3, channel.getRecipient());
            ps.setBoolean(4, channel.isEnabled());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        channel.setChannelId(rs.getInt(1));
                    }
                }
            }
            return channel;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public NotificationChannel findById(int channelId) {
        String sql = "SELECT * FROM NotificationChannels WHERE channel_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, channelId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToChannel(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<NotificationChannel> findByUserId(int userId) {
        List<NotificationChannel> channels = new ArrayList<>();
        String sql = "SELECT * FROM NotificationChannels WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    channels.add(mapRowToChannel(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return channels;
    }

    @Override
    public boolean update(NotificationChannel channel) {
        String sql = "UPDATE NotificationChannels SET channel_type=?, recipient=?, is_enabled=? WHERE channel_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, channel.getChannelType().name());
            ps.setString(2, channel.getRecipient());
            ps.setBoolean(3, channel.isEnabled());
            ps.setInt(4, channel.getChannelId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int channelId) {
        String sql = "DELETE FROM NotificationChannels WHERE channel_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, channelId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private NotificationChannel mapRowToChannel(ResultSet rs) throws SQLException {
        NotificationChannel channel = new NotificationChannel();
        channel.setChannelId(rs.getInt("channel_id"));
        channel.setUserId(rs.getInt("user_id"));
        channel.setChannelType(ChannelType.valueOf(rs.getString("channel_type")));
        channel.setRecipient(rs.getString("recipient"));
        channel.setEnabled(rs.getBoolean("is_enabled"));
        return channel;
    }
}
