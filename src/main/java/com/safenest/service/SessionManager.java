package com.safenest.service;

import com.safenest.model.Session;
import com.safenest.model.User;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton class for managing active user sessions in memory.
 */
public class SessionManager {

    private static SessionManager instance;
    private Map<Integer, Session> activeSessions;

    private SessionManager() {
        activeSessions = new HashMap<>();
    }

    /**
     * Returns the singleton instance of SessionManager.
     */
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Creates a new session for a user.
     * @param user The authenticated user.
     * @param ipAddress The IP address of the client.
     * @return The created Session object.
     */
    public Session createSession(User user, String ipAddress) {
        Session session = new Session();
        session.setUserId(user.getUserId());
        session.setLoginTime(new Timestamp(System.currentTimeMillis()));
        session.setIpAddress(ipAddress);
        session.setActive(true);
        
        // Assign a simulated Session ID for in-memory tracking (DB usually handles this)
        // For this logic, we use userId or a hash as the key, or generate a random ID.
        // Here we simulate a simple session ID generation based on time/user.
        int sessionId = (int) (System.currentTimeMillis() / 1000) + user.getUserId();
        session.setSessionId(sessionId);

        activeSessions.put(sessionId, session);
        return session;
    }

    /**
     * Validates if a session is active and exists.
     * @param sessionId The session ID to validate.
     * @return true if valid, false otherwise.
     */
    public boolean validateSession(int sessionId) {
        if (activeSessions.containsKey(sessionId)) {
            Session session = activeSessions.get(sessionId);
            return session.isActive();
        }
        return false;
    }

    /**
     * Terminates an active session.
     * @param sessionId The session ID to terminate.
     */
    public void terminateSession(int sessionId) {
        if (activeSessions.containsKey(sessionId)) {
            Session session = activeSessions.get(sessionId);
            session.setActive(false);
            session.setLogoutTime(new Timestamp(System.currentTimeMillis()));
            activeSessions.remove(sessionId);
            System.out.println("Session " + sessionId + " terminated.");
        }
    }

    /**
     * Retrieves a session by ID.
     * @param sessionId The session ID.
     * @return The Session object, or null if not found.
     */
    public Session getSession(int sessionId) {
        return activeSessions.get(sessionId);
    }
}