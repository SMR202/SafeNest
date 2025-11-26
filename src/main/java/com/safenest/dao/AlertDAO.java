package com.safenest.dao;

import com.safenest.model.Alert;
import com.safenest.model.enums.AlertStatus;
import java.util.List;

public interface AlertDAO {
    Alert create(Alert alert);
    Alert findById(int alertId);
    List<Alert> findByStatus(AlertStatus status);
    boolean updateStatus(int alertId, AlertStatus status);
    List<Alert> findAll();
}