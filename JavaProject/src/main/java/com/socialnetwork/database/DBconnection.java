package com.socialnetwork.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/social_media_app";
    private static final String USER = "root";  // your MySQL username
    private static final String PASSWORD = "manaswi@04";  // your MySQL password

    // Method to establish connection
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // Load MySQL driver (optional in newer versions)
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Connect to database
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Database connected successfully!");
        } catch (ClassNotFoundException e) {
            System.out.println("❌ MySQL Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed!");
            e.printStackTrace();
        }
        return connection;
    }
}
