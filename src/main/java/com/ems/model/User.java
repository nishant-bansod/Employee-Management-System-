package com.ems.model;

import java.util.Objects;

/**
 * User entity class representing system users with role-based access control.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class User {
    private int userId;
    private String username;
    private String password;
    private UserRole role;
    private int empId; // Reference to employee if applicable
    private boolean isActive = true; // User account status

    /**
     * Enum representing different user roles in the system
     */
    public enum UserRole {
        ADMIN("Admin"),
        MANAGER("Manager"),
        EMPLOYEE("Employee");

        private final String displayName;

        UserRole(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Default constructor
     */
    public User() {
    }

    /**
     * Parameterized constructor
     * 
     * @param userId User ID
     * @param username Username
     * @param password Password
     * @param role User role
     * @param empId Employee ID (if applicable)
     */
    public User(int userId, String username, String password, UserRole role, int empId) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.role = role;
        this.empId = empId;
    }

    /**
     * Constructor without userId (for new users)
     * 
     * @param username Username
     * @param password Password
     * @param role User role
     * @param empId Employee ID (if applicable)
     */
    public User(String username, String password, UserRole role, int empId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.empId = empId;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    /**
     * Check if user has admin privileges
     * 
     * @return true if user is admin
     */
    public boolean isAdmin() {
        return UserRole.ADMIN.equals(this.role);
    }

    /**
     * Check if user has manager privileges
     * 
     * @return true if user is manager
     */
    public boolean isManager() {
        return UserRole.MANAGER.equals(this.role);
    }

    /**
     * Check if user has employee privileges
     * 
     * @return true if user is employee
     */
    public boolean isEmployee() {
        return UserRole.EMPLOYEE.equals(this.role);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return userId == user.userId && Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", empId=" + empId +
                '}';
    }
}
