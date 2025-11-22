package com.safenest.service;

import com.safenest.dao.impl.UserDAOImpl;
import com.safenest.model.User;
import com.safenest.util.PasswordHasher;
import com.safenest.util.OTPGenerator;

public class AuthenticationService {

    private UserDAOImpl userDAO;
    private String currentOTP;
    private int currentUserId;

    public AuthenticationService() {
        this.userDAO = new UserDAOImpl();
    }

    /**
     * Authenticates a user by verifying login ID and password.
     * @param loginId The user's login ID.
     * @param password The raw password.
     * @return The User object if authentication is successful, null otherwise.
     */
    public User authenticate(String loginId, String password) {
        try {
            // Find user by loginId
            User user = userDAO.findByLoginId(loginId);

            // Verify password
            if (user != null && PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
                return user;
            }
        } catch (Exception e) {
            System.err.println("Error during authentication: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Generates an OTP for the specified user.
     * @param userId The ID of the user.
     * @return The generated OTP string.
     */
    public String generateOTP(int userId) {
        try {
            String otp = OTPGenerator.generateOTP();
            this.currentOTP = otp;
            this.currentUserId = userId;
            
            // In a real app, this would trigger an SMS/Email service
            System.out.println("OTP sent to user: " + otp);
            
            return otp;
        } catch (Exception e) {
            System.err.println("Error generating OTP: " + e.getMessage());
            return null;
        }
    }

    /**
     * Verifies the provided OTP for the user.
     * @param inputOTP The OTP entered by the user.
     * @param userId The ID of the user.
     * @return true if the OTP matches, false otherwise.
     */
    public boolean verifyOTP(String inputOTP, int userId) {
        if (this.currentUserId == userId && inputOTP != null && inputOTP.equals(this.currentOTP)) {
            // Clear OTP after successful verification to prevent reuse
            this.currentOTP = null;
            this.currentUserId = 0;
            return true;
        }
        return false;
    }

    /**
     * Registers a new user in the system.
     * @param user The user object containing raw password.
     * @return The created User object with hashed password.
     */
    public User registerUser(User user) {
        try {
            // Hash the password before saving
            String hashedPassword = PasswordHasher.hashPassword(user.getPasswordHash());
            user.setPasswordHash(hashedPassword);

            // Save user to database
            return userDAO.create(user);
        } catch (Exception e) {
            System.err.println("Error registering user: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}