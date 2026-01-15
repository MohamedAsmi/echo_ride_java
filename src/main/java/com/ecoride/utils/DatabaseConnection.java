package com.ecoride.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    
    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;
    private static String DRIVER;
    
    static {
        loadDatabaseProperties();
    }
    
    private static void loadDatabaseProperties() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("database.properties")) {
            
            if (input == null) {
                System.out.println("Sorry, unable to find database.properties");
                URL = "jdbc:mysql://localhost:3306/ecoride_db";
                USERNAME = "root";
                PASSWORD = "";
                DRIVER = "com.mysql.cj.jdbc.Driver";
                return;
            }
            
            props.load(input);
            URL = props.getProperty("db.url");
            USERNAME = props.getProperty("db.username");
            PASSWORD = props.getProperty("db.password");
            DRIVER = props.getProperty("db.driver");
            
        } catch (IOException e) {
            e.printStackTrace();
            URL = "jdbc:mysql://localhost:3306/ecoride_db";
            USERNAME = "root";
            PASSWORD = "";
            DRIVER = "com.mysql.cj.jdbc.Driver";
        }
    }
    

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver not found: " + DRIVER, e);
        }
    }
    

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
    

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
