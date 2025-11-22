package com.safenest.dao;

import com.safenest.model.Camera;
import java.util.List;

public interface CameraDAO {
    // Create inserts into BOTH Devices and Cameras tables
    Camera create(Camera camera);
    Camera findById(int cameraId);
    Camera findByDeviceId(int deviceId);
    List<Camera> findByHomeId(int homeId);
    boolean update(Camera camera);
}