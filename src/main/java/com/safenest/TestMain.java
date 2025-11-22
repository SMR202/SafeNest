package com.safenest;

import com.safenest.dao.HomeDAO;
import com.safenest.dao.UserDAO;
import com.safenest.dao.impl.HomeDAOImpl;
import com.safenest.dao.impl.UserDAOImpl;
import com.safenest.model.Home;
import com.safenest.model.User;
import com.safenest.model.enums.AccountStatus;
import com.safenest.model.enums.SystemMode;
import com.safenest.model.enums.UserRole;
import com.safenest.util.DatabaseConnection;
import com.safenest.util.PasswordHasher;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Random;

public class TestMain {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("🚀 Starting Backend Test...");
        System.out.println("==========================================");

        // 1. Test Database Connection
        testConnection();

        // 2. Initialize DAOs
        UserDAO userDAO = new UserDAOImpl();
        HomeDAO homeDAO = new HomeDAOImpl();

        // Generate random suffix to avoid Duplicate Key errors if run multiple times
        int randomId = new Random().nextInt(10000);
        String loginId = "testUser" + randomId;
        String email = "user" + randomId + "@example.com";

        // 3. Create a Test User
        System.out.println("\n--- Creating Test User ---");
        User newUser = new User();
        newUser.setName("Test User " + randomId);
        newUser.setEmail(email);
        newUser.setLoginId(loginId);
        // Important: Hash the password before saving!
        newUser.setPasswordHash(PasswordHasher.hashPassword("SecurePass123!")); 
        newUser.setPin("1234");
        newUser.setRole(UserRole.USER);
        newUser.setStatus(AccountStatus.ACTIVE);
        newUser.setPhone("555-0100");

        User createdUser = userDAO.create(newUser);

        if (createdUser != null && createdUser.getUserId() > 0) {
            System.out.println("✅ User Created Successfully!");
            System.out.println("   User ID: " + createdUser.getUserId());
            System.out.println("   Login ID: " + createdUser.getLoginId());
        } else {
            System.err.println("❌ Failed to create user.");
            return; // Exit if user creation fails
        }

        // 4. Retrieve the User by Login ID
        System.out.println("\n--- Retrieving User Details ---");
        User retrievedUser = userDAO.findByLoginId(loginId);

        if (retrievedUser != null) {
            System.out.println("✅ User Retrieved Successfully!");
            System.out.println("   Name: " + retrievedUser.getName());
            System.out.println("   Role: " + retrievedUser.getRole());
            System.out.println("   Status: " + retrievedUser.getStatus());
            System.out.println("   Hashed Password: " + retrievedUser.getPasswordHash());
        } else {
            System.err.println("❌ Failed to retrieve user.");
            return;
        }

        // 5. Create a Test Home for this User
        System.out.println("\n--- Creating Home for User ---");
        Home newHome = new Home();
        newHome.setUserId(retrievedUser.getUserId()); // Link to the user we just created
        newHome.setAddress("123 SafeNest Lane, Security City");
        newHome.setSystemMode(SystemMode.DISARMED);

        Home createdHome = homeDAO.create(newHome);

        if (createdHome != null && createdHome.getHomeId() > 0) {
            System.out.println("✅ Home Created Successfully!");
            System.out.println("   Home ID: " + createdHome.getHomeId());
            System.out.println("   Address: " + createdHome.getAddress());
            System.out.println("   Current Mode: " + createdHome.getSystemMode());
        } else {
            System.err.println("❌ Failed to create home.");
        }

        System.out.println("\n==========================================");
        System.out.println("🎉 Test Completed Successfully!");
        System.out.println("==========================================");
    }

    private static void testConnection() {
        System.out.print("Testing Database Connection... ");
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                System.out.println("✅ Connected!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Failed!");
            e.printStackTrace();
            System.exit(1);
        }
    }
}