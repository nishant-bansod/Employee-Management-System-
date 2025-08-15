package com.ems.util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection utility class providing connection management.
 * Implements singleton pattern for connection pool management.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class DBConnection {
    private static final Logger logger = LogManager.getLogger(DBConnection.class);
    private static final String CONFIG_FILE = "database.properties";
    
    private static String url;
    private static String username;
    private static String password;
    private static String driver;
    
    static {
        loadDatabaseProperties();
        try {
            Class.forName(driver);
            logger.info("Database driver loaded successfully: {}", driver);
        } catch (ClassNotFoundException e) {
            logger.error("Failed to load database driver: {}", driver, e);
            throw new RuntimeException("Database driver not found", e);
        }
    }

    /**
     * Load database configuration from properties file
     */
    private static void loadDatabaseProperties() {
        Properties props = new Properties();
        try (InputStream input = DBConnection.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                logger.warn("Database configuration file not found: {}. Using default values.", CONFIG_FILE);
                // Default values
                url = "jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC";
                username = "root";
                password = "password";
                driver = "com.mysql.cj.jdbc.Driver";
            } else {
                props.load(input);
                url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC");
                username = props.getProperty("db.username", "root");
                password = props.getProperty("db.password", "password");
                driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
                logger.info("Database properties loaded successfully");
            }
        } catch (IOException e) {
            logger.error("Error loading database properties", e);
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    /**
     * Get a database connection
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            logger.debug("Database connection established successfully");
            return connection;
        } catch (SQLException e) {
            logger.error("Failed to establish database connection", e);
            throw e;
        }
    }

    /**
     * Close database connection safely
     * 
     * @param connection Connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                logger.debug("Database connection closed successfully");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }

    /**
     * Test database connection
     * 
     * @return true if connection is successful
     */
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            logger.info("Database connection test successful");
            return true;
        } catch (SQLException e) {
            logger.error("Database connection test failed", e);
            return false;
        }
    }

    /**
     * Get database URL (for testing purposes)
     * 
     * @return database URL
     */
    public static String getUrl() {
        return url;
    }

    /**
     * Get database username (for testing purposes)
     * 
     * @return database username
     */
    public static String getUsername() {
        return username;
    }
}
