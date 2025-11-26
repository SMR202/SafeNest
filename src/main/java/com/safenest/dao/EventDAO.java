package com.safenest.dao;

import com.safenest.model.Event;
import java.util.List;

public interface EventDAO {
    Event create(Event event);
    Event findById(int eventId);
    List<Event> findByDeviceId(int deviceId);
    List<Event> findAll();
}