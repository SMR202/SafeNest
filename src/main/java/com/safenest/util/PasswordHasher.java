package com.safenest.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for secure password hashing using SHA-256 with Salt.
 */
public class PasswordHasher {

    // Using SecureRandom for cryptographically strong random numbers (Salt)
    private static final SecureRandom random = new SecureRandom();
    private static final String ALGORITHM = "SHA-256";

    /**
     * Hashes a plain text password using SHA-256 and a random Salt.
     * * @param plainPassword The password entered by the user.
     * @return A string containing the Salt and Hash, separated by ':'
     */
    public static String hashPassword(String plainPassword) {
        try {
            // 1. Generate a random 16-byte salt
            byte[] salt = new byte[16];
            random.nextBytes(salt);

            // 2. Hash the password with the salt
            String hash = hashWithSalt(plainPassword, salt);

            // 3. Return format: Base64(Salt):Hash
            // We must store the salt to verify the password later
            return Base64.getEncoder().encodeToString(salt) + ":" + hash;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password: Algorithm not found", e);
        }
    }

    /**
     * Verifies a plain password against the stored hashed password.
     * * @param plainPassword The password entered by the user (login attempt).
     * @param storedPassword The full string stored in the DB (Salt:Hash).
     * @return true if the password matches, false otherwise.
     */
    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        try {
            if (storedPassword == null || !storedPassword.contains(":")) {
                return false; // Invalid storage format
            }

            // 1. Split the stored string to get the Salt and the original Hash
            String[] parts = storedPassword.split(":");
            String saltString = parts[0];
            String originalHash = parts[1];

            // 2. Decode the salt back to bytes
            byte[] salt = Base64.getDecoder().decode(saltString);

            // 3. Hash the input password using the SAME salt
            String newHash = hashWithSalt(plainPassword, salt);

            // 4. Compare the new hash with the original hash
            return newHash.equals(originalHash);

        } catch (Exception e) {
            System.err.println("Error verifying password: " + e.getMessage());
            return false;
        }
    }

    /**
     * Helper method to perform the actual SHA-256 hashing.
     */
    private static String hashWithSalt(String password, byte[] salt) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
        
        // Add salt to the digest
        digest.update(salt);
        
        // Hash the password bytes
        byte[] hashBytes = digest.digest(password.getBytes());
        
        // Convert byte array to Base64 String for storage
        return Base64.getEncoder().encodeToString(hashBytes);
    }
    
    // Simple Test
    public static void main(String[] args) {
        String myPass = "Secret123!";
        
        // Hash it
        String stored = hashPassword(myPass);
        System.out.println("Stored in DB: " + stored);
        
        // Verify it
        boolean isMatch = verifyPassword("Secret123!", stored);
        System.out.println("Password Match: " + isMatch);
        
        boolean isWrong = verifyPassword("WrongPass", stored);
        System.out.println("Wrong Pass Match: " + isWrong);
    }
}