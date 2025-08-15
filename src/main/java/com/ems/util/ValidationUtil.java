package com.ems.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Utility class for input validation across the application.
 * Provides comprehensive validation methods for employee data.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class ValidationUtil {
    
    // Regex patterns for validation
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[+]?[0-9]{10,15}$");
    private static final Pattern NAME_PATTERN = 
        Pattern.compile("^[a-zA-Z\\s]{2,100}$");
    
    // Constants for validation
    private static final BigDecimal MIN_SALARY = new BigDecimal("1000.00");
    private static final BigDecimal MAX_SALARY = new BigDecimal("1000000.00");
    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 70;

    /**
     * Validate employee name
     * 
     * @param name Employee name to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return NAME_PATTERN.matcher(name.trim()).matches();
    }

    /**
     * Validate email address
     * 
     * @param email Email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validate phone number
     * 
     * @param phone Phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /**
     * Validate salary amount
     * 
     * @param salary Salary to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidSalary(BigDecimal salary) {
        if (salary == null) {
            return false;
        }
        return salary.compareTo(MIN_SALARY) >= 0 && salary.compareTo(MAX_SALARY) <= 0;
    }

    /**
     * Validate employee ID
     * 
     * @param empId Employee ID to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmployeeId(int empId) {
        return empId > 0;
    }

    /**
     * Validate department name
     * 
     * @param department Department name to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            return false;
        }
        return department.trim().length() >= 2 && department.trim().length() <= 50;
    }

    /**
     * Validate role
     * 
     * @param role Role to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return false;
        }
        return role.trim().length() >= 2 && role.trim().length() <= 50;
    }

    /**
     * Validate date joined
     * 
     * @param dateJoined Date to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidDateJoined(LocalDate dateJoined) {
        if (dateJoined == null) {
            return false;
        }
        LocalDate today = LocalDate.now();
        LocalDate minDate = today.minusYears(MAX_AGE - MIN_AGE);
        return !dateJoined.isAfter(today) && !dateJoined.isBefore(minDate);
    }

    /**
     * Validate username for user accounts
     * 
     * @param username Username to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return username.trim().length() >= 3 && username.trim().length() <= 50 &&
               username.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Validate password strength
     * 
     * @param password Password to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        // At least one uppercase, one lowercase, one digit
        return password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$");
    }

    /**
     * Get validation error message for name
     * 
     * @param name Name that failed validation
     * @return Error message
     */
    public static String getNameErrorMessage(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Name cannot be empty";
        }
        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            return "Name must be 2-100 characters long and contain only letters and spaces";
        }
        return "Invalid name format";
    }

    /**
     * Get validation error message for email
     * 
     * @param email Email that failed validation
     * @return Error message
     */
    public static String getEmailErrorMessage(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email cannot be empty";
        }
        return "Invalid email format. Please use format: user@domain.com";
    }

    /**
     * Get validation error message for phone
     * 
     * @param phone Phone that failed validation
     * @return Error message
     */
    public static String getPhoneErrorMessage(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone number cannot be empty";
        }
        return "Invalid phone number format. Please use 10-15 digits";
    }

    /**
     * Get validation error message for salary
     * 
     * @param salary Salary that failed validation
     * @return Error message
     */
    public static String getSalaryErrorMessage(BigDecimal salary) {
        if (salary == null) {
            return "Salary cannot be null";
        }
        if (salary.compareTo(MIN_SALARY) < 0) {
            return "Salary must be at least " + MIN_SALARY;
        }
        if (salary.compareTo(MAX_SALARY) > 0) {
            return "Salary cannot exceed " + MAX_SALARY;
        }
        return "Invalid salary amount";
    }

    /**
     * Sanitize string input by trimming whitespace
     * 
     * @param input Input string to sanitize
     * @return Sanitized string or null if input is null
     */
    public static String sanitizeString(String input) {
        return input != null ? input.trim() : null;
    }

    /**
     * Check if string is null or empty after trimming
     * 
     * @param input Input string to check
     * @return true if null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String input) {
        return input == null || input.trim().isEmpty();
    }
}
