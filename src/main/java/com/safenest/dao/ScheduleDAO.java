package com.safenest.dao;

import com.safenest.model.Schedule; // Assuming you have/will create this model
import java.util.List;

public interface ScheduleDAO {
    Schedule create(Schedule schedule);
    Schedule findById(int scheduleId);
    List<Schedule> findByHomeId(int homeId);
    boolean update(Schedule schedule);
    boolean delete(int scheduleId);
}