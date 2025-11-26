package com.example.util;

import com.safenest.model.Home;
import com.safenest.model.Session;
import com.safenest.model.User;
import com.safenest.service.*;
import com.safenest.dao.*;
import com.safenest.dao.impl.*;

/**
 * Singleton ApplicationContext to hold the current user session,
 * selected home, and initialized service instances.
 * 
 * This provides a centralized access point for backend services
 * and session state across all JavaFX controllers.
 */
public class ApplicationContext {

    private static ApplicationContext instance;

    // Session state
    private User currentUser;
    private Session currentSession;
    private Home currentHome;
    // Demo / simulation flags
    private boolean alertsSimulationEnabled = true;

    // Service layer (initialized once)
    private AuthenticationService authenticationService;
    private SessionManager sessionManager;
    private DeviceRegistry deviceRegistry;
    private AlertRuleEngine alertRuleEngine;
    private EventLogger eventLogger;
    private NotificationService notificationService;

    // DAO layer (initialized once)
    private UserDAO userDAO;
    private HomeDAO homeDAO;
    private DeviceDAO deviceDAO;
    private AlertDAO alertDAO;
    private ScheduleDAO scheduleDAO;
    private EventDAO eventDAO;
    private ZoneDAO zoneDAO;
    private SensorDAO sensorDAO;
    private CameraDAO cameraDAO;
    private AlertRuleDAO alertRuleDAO;
    private TestLogDAO testLogDAO;
    private NotificationChannelDAO notificationChannelDAO;

    /**
     * Private constructor for singleton pattern.
     * Initializes all services and DAOs.
     */
    private ApplicationContext() {
        initializeDAOs();
        initializeServices();
    }

    /**
     * Returns the singleton instance of ApplicationContext.
     */
    public static synchronized ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    /**
     * Initialize all DAO implementations.
     */
    private void initializeDAOs() {
        this.userDAO = new UserDAOImpl();
        this.homeDAO = new HomeDAOImpl();
        this.deviceDAO = new DeviceDAOImpl();
        this.alertDAO = new AlertDAOImpl();
        this.scheduleDAO = new ScheduleDAOImpl();
        this.eventDAO = new EventDAOImpl();
        this.zoneDAO = new ZoneDAOImpl();
        this.sensorDAO = new SensorDAOImpl();
        this.cameraDAO = new CameraDAOImpl();
        this.alertRuleDAO = new AlertRuleDAOImpl();
        this.testLogDAO = new TestLogDAOImpl();
        this.notificationChannelDAO = new NotificationChannelDAOImpl();
    }

    /**
     * Initialize all service layer components.
     */
    private void initializeServices() {
        this.authenticationService = new AuthenticationService();
        this.sessionManager = SessionManager.getInstance();
        this.deviceRegistry = new DeviceRegistry();
        this.alertRuleEngine = new AlertRuleEngine();
        this.eventLogger = new EventLogger();
        this.notificationService = new NotificationService();
    }

    // ==================== Session Management ====================

    /**
     * Sets the current user and creates a session.
     */
    public void setCurrentUser(User user, String ipAddress) {
        this.currentUser = user;
        this.currentSession = sessionManager.createSession(user, ipAddress);
    }

    /**
     * Gets the currently logged-in user.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Gets the current active session.
     */
    public Session getCurrentSession() {
        return currentSession;
    }

    /**
     * Sets the currently selected home.
     */
    public void setCurrentHome(Home home) {
        this.currentHome = home;
    }

    /**
     * Gets the currently selected home.
     */
    public Home getCurrentHome() {
        return currentHome;
    }

    /**
     * Checks if a user is currently logged in.
     */
    public boolean isLoggedIn() {
        return currentUser != null && currentSession != null && currentSession.isActive();
    }

    /**
     * Logs out the current user and clears the session.
     */
    public void logout() {
        if (currentSession != null) {
            sessionManager.terminateSession(currentSession.getSessionId());
        }
        this.currentUser = null;
        this.currentSession = null;
        this.currentHome = null;
    }

    // ==================== Service Getters ====================

    public AuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public DeviceRegistry getDeviceRegistry() {
        return deviceRegistry;
    }

    public AlertRuleEngine getAlertRuleEngine() {
        return alertRuleEngine;
    }

    public EventLogger getEventLogger() {
        return eventLogger;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    // ==================== DAO Getters ====================

    public UserDAO getUserDAO() {
        return userDAO;
    }

    public HomeDAO getHomeDAO() {
        return homeDAO;
    }

    public DeviceDAO getDeviceDAO() {
        return deviceDAO;
    }

    public AlertDAO getAlertDAO() {
        return alertDAO;
    }

    public ScheduleDAO getScheduleDAO() {
        return scheduleDAO;
    }

    public EventDAO getEventDAO() {
        return eventDAO;
    }

    public ZoneDAO getZoneDAO() {
        return zoneDAO;
    }

    public SensorDAO getSensorDAO() {
        return sensorDAO;
    }

    public CameraDAO getCameraDAO() {
        return cameraDAO;
    }

    public AlertRuleDAO getAlertRuleDAO() {
        return alertRuleDAO;
    }

    public TestLogDAO getTestLogDAO() {
        return testLogDAO;
    }

    public NotificationChannelDAO getNotificationChannelDAO() {
        return notificationChannelDAO;
    }

    // ==================== Demo / test helpers ====================

    public boolean isAlertsSimulationEnabled() {
        return alertsSimulationEnabled;
    }

    public void setAlertsSimulationEnabled(boolean alertsSimulationEnabled) {
        this.alertsSimulationEnabled = alertsSimulationEnabled;
    }

}
