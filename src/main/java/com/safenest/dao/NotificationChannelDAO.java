package com.safenest.dao;

import com.safenest.model.NotificationChannel;
import java.util.List;

public interface NotificationChannelDAO {
    NotificationChannel create(NotificationChannel channel);

    NotificationChannel findById(int channelId);

    List<NotificationChannel> findByUserId(int userId);

    boolean update(NotificationChannel channel);

    boolean delete(int channelId);
}
