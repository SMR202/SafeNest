package com.safenest.dao;

import com.safenest.model.Sensor;
import java.util.List;

public interface SensorDAO {
    // Create inserts into BOTH Devices and Sensors tables
    Sensor create(Sensor sensor);
    Sensor findById(int sensorId);
    Sensor findByDeviceId(int deviceId);
    List<Sensor> findByHomeId(int homeId);
    boolean update(Sensor sensor);
}