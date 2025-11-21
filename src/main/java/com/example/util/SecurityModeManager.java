package com.example.util;

public class SecurityModeManager {
    private static SecurityModeManager instance;
    private String currentMode = "disarmed";

    private SecurityModeManager() {
    }

    public static SecurityModeManager getInstance() {
        if (instance == null) {
            instance = new SecurityModeManager();
        }
        return instance;
    }

    public String getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(String mode) {
        this.currentMode = mode;
        System.out.println("Security mode set to: " + mode);
    }
}
