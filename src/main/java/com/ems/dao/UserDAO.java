package com.ems.dao;

import com.ems.model.User;
import com.ems.util.DBConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Data Access Object for User entity
 * Handles user authentication and management
 * 
 * @author EMS Team
 * @version 1.0
 */
public class UserDAO {
    
    private static final Logger logger = LogManager.getLogger(UserDAO.class);
    
    // SQL queries
    private static final String AUTHENTICATE_USER = 
        "SELECT user_id, username, password, role, emp_id, is_active FROM users " +
        "WHERE username = ? AND password = ? AND is_active = TRUE";
    
    private static final String GET_USER_BY_USERNAME = 
        "SELECT user_id, username, password, role, emp_id, is_active FROM users " +
        "WHERE username = ?";
    
    private static final String ADD_USER = 
        "INSERT INTO users (username, password, role, emp_id) VALUES (?, ?, ?, ?)";
    
    private static final String UPDATE_USER = 
        "UPDATE users SET password = ?, role = ?, is_active = ? WHERE user_id = ?";
    
    private static final String DELETE_USER = 
        "DELETE FROM users WHERE user_id = ?";
    
    /**
     * Authenticate user with username and password
     * 
     * @param username Username to authenticate
     * @param password Password to authenticate
     * @return Optional<User> if authentication successful, empty otherwise
     */
    public Optional<User> authenticateUser(String username, String password) {
        if (username == null || password == null) {
            logger.warn("Authentication attempt with null username or password");
            return Optional.empty();
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(AUTHENTICATE_USER)) {
            
            stmt.setString(1, username.trim());
            stmt.setString(2, password);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        User.UserRole.valueOf(rs.getString("role")),
                        rs.getInt("emp_id")
                    );
                    user.setUserId(rs.getInt("user_id"));
                    user.setActive(rs.getBoolean("is_active"));
                    
                    logger.info("User authenticated successfully: {}", username);
                    return Optional.of(user);
                } else {
                    logger.warn("Authentication failed for username: {}", username);
                    return Optional.empty();
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error during user authentication for username: {}", username, e);
            return Optional.empty();
        }
    }
    
    /**
     * Get user by username
     * 
     * @param username Username to search for
     * @return Optional<User> if found, empty otherwise
     */
    public Optional<User> getUserByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(GET_USER_BY_USERNAME)) {
            
            stmt.setString(1, username.trim());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        User.UserRole.valueOf(rs.getString("role")),
                        rs.getInt("emp_id")
                    );
                    user.setUserId(rs.getInt("user_id"));
                    user.setActive(rs.getBoolean("is_active"));
                    
                    return Optional.of(user);
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error getting user by username: {}", username, e);
        }
        
        return Optional.empty();
    }
    
    /**
     * Add new user
     * 
     * @param user User to add
     * @return User ID if successful, -1 otherwise
     */
    public int addUser(User user) {
        if (user == null) {
            logger.error("Cannot add null user");
            return -1;
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(ADD_USER, PreparedStatement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            stmt.setInt(4, user.getEmpId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        logger.info("User added successfully with ID: {}", userId);
                        return userId;
                    }
                }
            }
            
        } catch (SQLException e) {
            logger.error("Error adding user: {}", user.getUsername(), e);
        }
        
        return -1;
    }
    
    /**
     * Update user
     * 
     * @param user User to update
     * @return true if successful, false otherwise
     */
    public boolean updateUser(User user) {
        if (user == null || user.getUserId() <= 0) {
            logger.error("Cannot update null user or user without ID");
            return false;
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(UPDATE_USER)) {
            
            stmt.setString(1, user.getPassword());
            stmt.setString(2, user.getRole().name());
            stmt.setBoolean(3, user.isActive());
            stmt.setInt(4, user.getUserId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("User updated successfully: {}", user.getUsername());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error updating user: {}", user.getUsername(), e);
        }
        
        return false;
    }
    
    /**
     * Delete user
     * 
     * @param userId User ID to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteUser(int userId) {
        if (userId <= 0) {
            logger.error("Cannot delete user with invalid ID: {}", userId);
            return false;
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(DELETE_USER)) {
            
            stmt.setInt(1, userId);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                logger.info("User deleted successfully with ID: {}", userId);
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error deleting user with ID: {}", userId, e);
        }
        
        return false;
    }
}
