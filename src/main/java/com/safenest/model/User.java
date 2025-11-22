package com.safenest.model;

import java.sql.Timestamp;
import com.safenest.model.enums.UserRole;
import com.safenest.model.enums.AccountStatus;
import com.safenest.util.PasswordHasher; // Import the hasher you created

public class User {
    private int userId;
    private String name;
    private String email;
    private String loginId;
    private String passwordHash;
    private String pin;
    private UserRole role;
    private AccountStatus status;
    private String phone;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Default Constructor
    public User() {}

    // Full Constructor
    public User(int userId, String name, String email, String loginId, String passwordHash, String pin, 
                UserRole role, AccountStatus status, String phone, Timestamp createdAt, Timestamp updatedAt) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.pin = pin;
        this.role = role;
        this.status = status;
        this.phone = phone;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // --- Business Logic Methods ---

    /**
     * Validates the password using the PasswordHasher utility.
     */
    public boolean validateCredentials(String inputPassword) {
        if (this.passwordHash == null || inputPassword == null) return false;
        return PasswordHasher.verifyPassword(inputPassword, this.passwordHash);
    }

    /**
     * Verifies the security PIN.
     */
    public boolean verifyPIN(String inputPin) {
        if (this.pin == null || inputPin == null) return false;
        return this.pin.equals(inputPin);
    }

    /**
     * Checks if the account is active.
     */
    public boolean isActive() {
        return this.status == AccountStatus.ACTIVE;
    }

    /**
     * Checks permissions based on Role.
     */
    public boolean hasPermission(String action) {
        if (this.role == UserRole.ADMIN) return true; // Admin can do anything
        
        if (this.role == UserRole.USER) {
            // Users cannot delete users or access system configs
            return !action.equalsIgnoreCase("DELETE_USER") && 
                   !action.equalsIgnoreCase("SYSTEM_CONFIG");
        }
        
        if (this.role == UserRole.GUEST) {
            // Guests can only view
            return action.startsWith("VIEW");
        }
        return false;
    }

    // --- Getters and Setters ---
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
}