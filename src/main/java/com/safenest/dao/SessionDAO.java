package com.safenest.dao;

import com.safenest.model.Session;
import java.util.List;

public interface SessionDAO {
    Session create(Session session);
    Session findById(int sessionId);
    List<Session> findByUserId(int userId);
    Session findActiveSessionByUserId(int userId);
    boolean logout(int sessionId); // Updates logout_time and sets isActive = false
    boolean delete(int sessionId);
}