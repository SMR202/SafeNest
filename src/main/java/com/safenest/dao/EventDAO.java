package com.safenest.dao;

import com.safenest.model.Event;
import com.safenest.model.enums.EventType;
import java.sql.Timestamp;
import java.util.List;

public interface EventDAO {
    Event create(Event event);

    Event findById(int eventId);

    List<Event> findByDeviceId(int deviceId);

    List<Event> findAll();

    List<Event> findByFilters(Timestamp startDate, Timestamp endDate, Integer deviceId, EventType eventType);
}