package com.safenest.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // SQL Server Authentication - Updated with your actual server name
    private static final String DB_URL =
            "jdbc:sqlserver://localhost:1433;"
                    + "databaseName=SafeNestDatabase;"
                    + "encrypt=false;"
                    + "trustServerCertificate=true;"
                    + "loginTimeout=30;";


    private static final String DB_USER = "SafeNestUser";
    private static final String DB_PASS = "StrongPassword123!";

    private DatabaseConnection() {
        // Private constructor
    }

    public static Connection getConnection() throws SQLException {
        try {
            System.out.println("🔄 Connecting to: DESKTOP-PSTRBT2\\SQLEXPRESS");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("✅ Connection successful!");
            return conn;
        } catch (SQLException e) {
            System.err.println("❌ Connection Failed!");
            System.err.println("Error Code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            throw e;
        }
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("✅ Connected successfully to SafeNestDatabase!");
                System.out.println("Database: " + conn.getCatalog());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
