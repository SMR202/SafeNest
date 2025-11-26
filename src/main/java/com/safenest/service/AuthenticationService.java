package com.safenest.service;

import com.safenest.dao.impl.UserDAOImpl;
import com.safenest.model.User;
import com.safenest.util.OTPGenerator;
import com.safenest.util.PasswordHasher;

public class AuthenticationService {

    private final UserDAOImpl userDAO;
    private String currentOTP;
    private int currentUserId;

    public AuthenticationService() {
        this.userDAO = new UserDAOImpl();
    }

    /**
     * Authenticates a user by verifying login ID and password.
     *
     * @param loginId  The user's login ID (we use email as loginId).
     * @param password The raw password entered by the user.
     * @return The User object if authentication is successful, null otherwise.
     */
    public User authenticate(String loginId, String password) {
        try {
            // Find user by loginId
            User user = userDAO.findByLoginId(loginId);
            if (user == null) {
                return null;
            }

            String storedHash = user.getPasswordHash();
            if (storedHash == null || storedHash.isEmpty()) {
                return null;
            }

            // Verify password using PasswordHasher
            boolean valid = PasswordHasher.verifyPassword(password, storedHash);
            if (!valid) {
                return null;
            }

            // At this point password is correct
            return user;
        } catch (Exception e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generates a 6-digit OTP for the given user and stores it in memory.
     * This OTP will be checked later in verifyOtp.
     */
    public String generateOtpForUser(User user) {
        if (user == null) {
            return null;
        }

        String otp = OTPGenerator.generateOTP();
        this.currentUserId = user.getUserId();
        this.currentOTP = otp;

        System.out.println("🔐 Generated OTP for user " + user.getEmail() + ": " + otp);
        return otp;
    }

    /**
     * Verifies the OTP entered by the user.
     *
     * @param userId   ID of the user who is logging in.
     * @param inputOtp OTP entered by the user.
     * @return true if OTP is valid for that user, false otherwise.
     */
    public boolean verifyOtp(int userId, String inputOtp) {
        if (currentOTP == null) {
            return false;
        }

        if (this.currentUserId != userId) {
            return false;
        }

        boolean valid = OTPGenerator.validateOTP(inputOtp, currentOTP);
        if (valid) {
            // Clear OTP after successful use
            this.currentOTP = null;
            this.currentUserId = 0;
        }
        return valid;
    }

    /**
     * Registers a new user in the system.
     * Expects user.getPasswordHash() to contain the raw password.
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
