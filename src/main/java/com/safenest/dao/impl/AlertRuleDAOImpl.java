package com.safenest.dao.impl;

import com.safenest.dao.AlertRuleDAO;
import com.safenest.model.AlertRule; // Ensure this class exists in com.safenest.model
import com.safenest.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertRuleDAOImpl implements AlertRuleDAO {

    @Override
    public AlertRule create(AlertRule rule) {
        String sql = "INSERT INTO AlertRules (home_id, condition, priority, active_from, active_to, is_active) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, rule.getHomeId());
            ps.setString(2, rule.getCondition());
            ps.setInt(3, rule.getPriority());
            ps.setTime(4, rule.getActiveFrom());
            ps.setTime(5, rule.getActiveTo());
            ps.setBoolean(6, rule.isActive());

            if (ps.executeUpdate() > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next())
                        rule.setRuleId(rs.getInt(1));
                }
            }
            return rule;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public AlertRule findById(int ruleId) {
        String sql = "SELECT * FROM AlertRules WHERE rule_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapRowToRule(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<AlertRule> findByHomeId(int homeId) {
        List<AlertRule> list = new ArrayList<>();
        String sql = "SELECT * FROM AlertRules WHERE home_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, homeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    list.add(mapRowToRule(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean update(AlertRule rule) {
        String sql = "UPDATE AlertRules SET condition=?, priority=?, active_from=?, active_to=?, is_active=? WHERE rule_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rule.getCondition());
            ps.setInt(2, rule.getPriority());
            ps.setTime(3, rule.getActiveFrom());
            ps.setTime(4, rule.getActiveTo());
            ps.setBoolean(5, rule.isActive());
            ps.setInt(6, rule.getRuleId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(int ruleId) {
        String sql = "DELETE FROM AlertRules WHERE rule_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private AlertRule mapRowToRule(ResultSet rs) throws SQLException {
        // Assuming a simple POJO for AlertRule
        // You may need to create this class if you haven't already
        AlertRule r = new AlertRule();
        r.setRuleId(rs.getInt("rule_id"));
        r.setHomeId(rs.getInt("home_id"));
        r.setCondition(rs.getString("condition"));
        r.setPriority(rs.getInt("priority"));
        r.setActiveFrom(rs.getTime("active_from"));
        r.setActiveTo(rs.getTime("active_to"));
        r.setActive(rs.getBoolean("is_active"));
        return r;
    }

    @Override
    public boolean addChannelToRule(int ruleId, int channelId) {
        String sql = "INSERT INTO RuleChannels (rule_id, channel_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            ps.setInt(2, channelId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean removeChannelFromRule(int ruleId, int channelId) {
        String sql = "DELETE FROM RuleChannels WHERE rule_id=? AND channel_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            ps.setInt(2, channelId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Integer> getChannelsForRule(int ruleId) {
        List<Integer> channelIds = new ArrayList<>();
        String sql = "SELECT channel_id FROM RuleChannels WHERE rule_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    channelIds.add(rs.getInt("channel_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return channelIds;
    }

    @Override
    public boolean clearChannelsForRule(int ruleId) {
        String sql = "DELETE FROM RuleChannels WHERE rule_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ruleId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}