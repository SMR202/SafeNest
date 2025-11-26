package com.safenest.dao;

import com.safenest.model.Device;
import java.util.List;

public interface DeviceDAO {
    Device create(Device device);
    Device findById(int deviceId);
    List<Device> findByHomeId(int homeId);
    boolean update(Device device);
    boolean delete(int deviceId);
}