package com.ems.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ValidationUtil
 * Tests all validation methods for input validation
 * 
 * @author EMS Team
 * @version 1.0
 */
class ValidationUtilTest {

    @Test
    @DisplayName("Test valid name validation")
    void testValidName() {
        assertTrue(ValidationUtil.isValidName("John Doe"));
        assertTrue(ValidationUtil.isValidName("Jane Smith"));
        assertTrue(ValidationUtil.isValidName("A"));
        assertTrue(ValidationUtil.isValidName("A".repeat(100)));
    }

    @Test
    @DisplayName("Test invalid name validation")
    void testInvalidName() {
        assertFalse(ValidationUtil.isValidName(null));
        assertFalse(ValidationUtil.isValidName(""));
        assertFalse(ValidationUtil.isValidName("   "));
        assertFalse(ValidationUtil.isValidName("John123"));
        assertFalse(ValidationUtil.isValidName("John@Doe"));
        assertFalse(ValidationUtil.isValidName("A".repeat(101)));
    }

    @Test
    @DisplayName("Test valid email validation")
    void testValidEmail() {
        assertTrue(ValidationUtil.isValidEmail("john.doe@company.com"));
        assertTrue(ValidationUtil.isValidEmail("jane@example.org"));
        assertTrue(ValidationUtil.isValidEmail("user+tag@domain.co.uk"));
        assertTrue(ValidationUtil.isValidEmail("test123@test-domain.com"));
    }

    @Test
    @DisplayName("Test invalid email validation")
    void testInvalidEmail() {
        assertFalse(ValidationUtil.isValidEmail(null));
        assertFalse(ValidationUtil.isValidEmail(""));
        assertFalse(ValidationUtil.isValidEmail("   "));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("@domain.com"));
        assertFalse(ValidationUtil.isValidEmail("user@"));
        assertFalse(ValidationUtil.isValidEmail("user@domain"));
    }

    @Test
    @DisplayName("Test valid phone validation")
    void testValidPhone() {
        assertTrue(ValidationUtil.isValidPhone("1234567890"));
        assertTrue(ValidationUtil.isValidPhone("0987654321"));
        assertTrue(ValidationUtil.isValidPhone("+1234567890"));
        assertTrue(ValidationUtil.isValidPhone("123456789012345"));
    }

    @Test
    @DisplayName("Test invalid phone validation")
    void testInvalidPhone() {
        assertFalse(ValidationUtil.isValidPhone(null));
        assertFalse(ValidationUtil.isValidPhone(""));
        assertFalse(ValidationUtil.isValidPhone("   "));
        assertFalse(ValidationUtil.isValidPhone("123"));
        assertFalse(ValidationUtil.isValidPhone("1234567890123456"));
        assertFalse(ValidationUtil.isValidPhone("123-456-7890"));
        assertFalse(ValidationUtil.isValidPhone("(123) 456-7890"));
    }

    @Test
    @DisplayName("Test valid salary validation")
    void testValidSalary() {
        assertTrue(ValidationUtil.isValidSalary(new BigDecimal("1000.00")));
        assertTrue(ValidationUtil.isValidSalary(new BigDecimal("50000.00")));
        assertTrue(ValidationUtil.isValidSalary(new BigDecimal("1000000.00")));
    }

    @Test
    @DisplayName("Test invalid salary validation")
    void testInvalidSalary() {
        assertFalse(ValidationUtil.isValidSalary(null));
        assertFalse(ValidationUtil.isValidSalary(new BigDecimal("999.99")));
        assertFalse(ValidationUtil.isValidSalary(new BigDecimal("1000000.01")));
        assertFalse(ValidationUtil.isValidSalary(new BigDecimal("-1000.00")));
    }

    @Test
    @DisplayName("Test valid employee ID validation")
    void testValidEmployeeId() {
        assertTrue(ValidationUtil.isValidEmployeeId(1));
        assertTrue(ValidationUtil.isValidEmployeeId(100));
        assertTrue(ValidationUtil.isValidEmployeeId(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("Test invalid employee ID validation")
    void testInvalidEmployeeId() {
        assertFalse(ValidationUtil.isValidEmployeeId(0));
        assertFalse(ValidationUtil.isValidEmployeeId(-1));
        assertFalse(ValidationUtil.isValidEmployeeId(Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("Test valid department validation")
    void testValidDepartment() {
        assertTrue(ValidationUtil.isValidDepartment("IT"));
        assertTrue(ValidationUtil.isValidDepartment("Human Resources"));
        assertTrue(ValidationUtil.isValidDepartment("A".repeat(50)));
    }

    @Test
    @DisplayName("Test invalid department validation")
    void testInvalidDepartment() {
        assertFalse(ValidationUtil.isValidDepartment(null));
        assertFalse(ValidationUtil.isValidDepartment(""));
        assertFalse(ValidationUtil.isValidDepartment("   "));
        assertFalse(ValidationUtil.isValidDepartment("A"));
        assertFalse(ValidationUtil.isValidDepartment("A".repeat(51)));
    }

    @Test
    @DisplayName("Test valid role validation")
    void testValidRole() {
        assertTrue(ValidationUtil.isValidRole("Developer"));
        assertTrue(ValidationUtil.isValidRole("Manager"));
        assertTrue(ValidationUtil.isValidRole("A".repeat(50)));
    }

    @Test
    @DisplayName("Test invalid role validation")
    void testInvalidRole() {
        assertFalse(ValidationUtil.isValidRole(null));
        assertFalse(ValidationUtil.isValidRole(""));
        assertFalse(ValidationUtil.isValidRole("   "));
        assertFalse(ValidationUtil.isValidRole("A"));
        assertFalse(ValidationUtil.isValidRole("A".repeat(51)));
    }

    @Test
    @DisplayName("Test valid date joined validation")
    void testValidDateJoined() {
        LocalDate today = LocalDate.now();
        LocalDate pastDate = today.minusYears(5);
        LocalDate recentDate = today.minusDays(1);
        
        assertTrue(ValidationUtil.isValidDateJoined(today));
        assertTrue(ValidationUtil.isValidDateJoined(pastDate));
        assertTrue(ValidationUtil.isValidDateJoined(recentDate));
    }

    @Test
    @DisplayName("Test invalid date joined validation")
    void testInvalidDateJoined() {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(1);
        LocalDate tooOldDate = today.minusYears(100);
        
        assertFalse(ValidationUtil.isValidDateJoined(null));
        assertFalse(ValidationUtil.isValidDateJoined(futureDate));
        assertFalse(ValidationUtil.isValidDateJoined(tooOldDate));
    }

    @Test
    @DisplayName("Test valid username validation")
    void testValidUsername() {
        assertTrue(ValidationUtil.isValidUsername("john_doe"));
        assertTrue(ValidationUtil.isValidUsername("user123"));
        assertTrue(ValidationUtil.isValidUsername("admin"));
        assertTrue(ValidationUtil.isValidUsername("a".repeat(50)));
    }

    @Test
    @DisplayName("Test invalid username validation")
    void testInvalidUsername() {
        assertFalse(ValidationUtil.isValidUsername(null));
        assertFalse(ValidationUtil.isValidUsername(""));
        assertFalse(ValidationUtil.isValidUsername("   "));
        assertFalse(ValidationUtil.isValidUsername("ab"));
        assertFalse(ValidationUtil.isValidUsername("a".repeat(51)));
        assertFalse(ValidationUtil.isValidUsername("user@name"));
        assertFalse(ValidationUtil.isValidUsername("user-name"));
    }

    @Test
    @DisplayName("Test valid password validation")
    void testValidPassword() {
        assertTrue(ValidationUtil.isValidPassword("Password123"));
        assertTrue(ValidationUtil.isValidPassword("MySecurePass1"));
        assertTrue(ValidationUtil.isValidPassword("Abc123def"));
    }

    @Test
    @DisplayName("Test invalid password validation")
    void testInvalidPassword() {
        assertFalse(ValidationUtil.isValidPassword(null));
        assertFalse(ValidationUtil.isValidPassword(""));
        assertFalse(ValidationUtil.isValidPassword("short"));
        assertFalse(ValidationUtil.isValidPassword("password"));
        assertFalse(ValidationUtil.isValidPassword("PASSWORD"));
        assertFalse(ValidationUtil.isValidPassword("12345678"));
        assertFalse(ValidationUtil.isValidPassword("Password"));
    }

    @Test
    @DisplayName("Test name error message")
    void testNameErrorMessage() {
        assertEquals("Name cannot be empty", ValidationUtil.getNameErrorMessage(""));
        assertEquals("Name cannot be empty", ValidationUtil.getNameErrorMessage(null));
        assertEquals("Name must be 2-100 characters long and contain only letters and spaces", 
                     ValidationUtil.getNameErrorMessage("John123"));
    }

    @Test
    @DisplayName("Test email error message")
    void testEmailErrorMessage() {
        assertEquals("Email cannot be empty", ValidationUtil.getEmailErrorMessage(""));
        assertEquals("Email cannot be empty", ValidationUtil.getEmailErrorMessage(null));
        assertEquals("Invalid email format. Please use format: user@domain.com", 
                     ValidationUtil.getEmailErrorMessage("invalid-email"));
    }

    @Test
    @DisplayName("Test phone error message")
    void testPhoneErrorMessage() {
        assertEquals("Phone number cannot be empty", ValidationUtil.getPhoneErrorMessage(""));
        assertEquals("Phone number cannot be empty", ValidationUtil.getPhoneErrorMessage(null));
        assertEquals("Invalid phone number format. Please use 10-15 digits", 
                     ValidationUtil.getPhoneErrorMessage("123"));
    }

    @Test
    @DisplayName("Test salary error message")
    void testSalaryErrorMessage() {
        assertEquals("Salary cannot be null", ValidationUtil.getSalaryErrorMessage(null));
        assertTrue(ValidationUtil.getSalaryErrorMessage(new BigDecimal("999.99"))
                   .contains("Salary must be at least"));
        assertTrue(ValidationUtil.getSalaryErrorMessage(new BigDecimal("1000000.01"))
                   .contains("Salary cannot exceed"));
    }

    @Test
    @DisplayName("Test string sanitization")
    void testSanitizeString() {
        assertEquals("hello", ValidationUtil.sanitizeString("  hello  "));
        assertEquals("world", ValidationUtil.sanitizeString("world"));
        assertNull(ValidationUtil.sanitizeString(null));
        assertEquals("", ValidationUtil.sanitizeString(""));
    }

    @Test
    @DisplayName("Test null or empty check")
    void testIsNullOrEmpty() {
        assertTrue(ValidationUtil.isNullOrEmpty(null));
        assertTrue(ValidationUtil.isNullOrEmpty(""));
        assertTrue(ValidationUtil.isNullOrEmpty("   "));
        assertFalse(ValidationUtil.isNullOrEmpty("hello"));
        assertFalse(ValidationUtil.isNullOrEmpty("  hello  "));
    }
}
