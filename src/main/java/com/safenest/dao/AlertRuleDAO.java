package com.safenest.dao;

import com.safenest.model.AlertRule; // Assuming you have/will create this model
import java.util.List;

public interface AlertRuleDAO {
    AlertRule create(AlertRule rule);
    AlertRule findById(int ruleId);
    List<AlertRule> findByHomeId(int homeId);
    boolean update(AlertRule rule);
    boolean delete(int ruleId);
}