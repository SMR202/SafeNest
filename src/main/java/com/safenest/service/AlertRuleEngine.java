package com.safenest.service;

import com.safenest.model.Alert;
import com.safenest.model.AlertRule;
import com.safenest.model.Event;
import com.safenest.model.enums.AlertStatus;
import com.safenest.model.enums.Severity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AlertRuleEngine {

    private List<AlertRule> rules = new ArrayList<>();

    /**
     * Loads alert rules for a specific home into memory.
     */
    public void loadRules(int homeId) {
        // Demo: Create mock rules
        AlertRule rule1 = new AlertRule(homeId, "Motion Detected at Night", 1, null, null, true);
        AlertRule rule2 = new AlertRule(homeId, "Door Open when Armed", 2, null, null, true);
        
        rules.add(rule1);
        rules.add(rule2);
        
        System.out.println("Loaded " + rules.size() + " rules for home " + homeId);
    }

    /**
     * Evaluates an event against loaded rules to determine if an alert is needed.
     */
    public Alert evaluateEvent(Event event) {
        // Logic to check if event should trigger alert
        // For demo, we assume High/Critical severity triggers alerts
        boolean shouldTrigger = event.getSeverity() == Severity.HIGH || event.getSeverity() == Severity.CRITICAL;

        if (shouldTrigger) {
            Alert alert = new Alert();
            alert.setEventId(event.getEventId());
            alert.setAlertType("Security Breach");
            alert.setStatus(AlertStatus.PENDING);
            alert.setTimestamp(new Timestamp(System.currentTimeMillis()));
            alert.setEscalated(false);

            System.out.println("Alert created for event: " + event.getEventId());
            return alert;
        }
        
        return null;
    }

    /**
     * Adds a new rule to the engine.
     */
    public void addRule(AlertRule rule) {
        rules.add(rule);
    }

    /**
     * Removes a rule from the engine.
     */
    public void removeRule(int ruleId) {
        rules.removeIf(r -> r.getRuleId() == ruleId);
    }

    /**
     * Returns rules that match a specific event context.
     */
    public List<AlertRule> matchRules(Event event) {
        // For demo, return all loaded rules
        return rules;
    }
}