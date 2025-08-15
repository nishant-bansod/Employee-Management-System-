package com.ems.dao;

import com.ems.model.Employee;
import com.ems.util.DBConnection;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for EmployeeDAO
 * Tests CRUD operations and database functionality
 * 
 * @author EMS Team
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EmployeeDAOTest {
    
    private static EmployeeDAO employeeDAO;
    private static Employee testEmployee;
    
    @BeforeAll
    static void setUp() throws Exception {
        employeeDAO = new EmployeeDAO();
        
        // Create test employee
        testEmployee = new Employee(
            "John Doe",
            "IT",
            "Developer",
            new BigDecimal("50000.00"),
            "john.doe@company.com",
            "1234567890",
            LocalDate.of(2023, 1, 15)
        );
        
        // Setup test database
        setupTestDatabase();
    }
    
    @AfterAll
    static void tearDown() throws Exception {
        cleanupTestDatabase();
    }
    
    /**
     * Setup test database with employees table
     */
    private static void setupTestDatabase() throws Exception {
        try (Connection connection = DBConnection.getConnection();
             Statement stmt = connection.createStatement()) {
            
            // Create employees table if not exists
            String createTableSQL = """
                CREATE TABLE IF NOT EXISTS employees (
                    emp_id INT PRIMARY KEY AUTO_INCREMENT,
                    name VARCHAR(100) NOT NULL,
                    department VARCHAR(50) NOT NULL,
                    role VARCHAR(50) NOT NULL,
                    salary DECIMAL(10,2) NOT NULL,
                    email VARCHAR(100) UNIQUE NOT NULL,
                    phone VARCHAR(15) UNIQUE NOT NULL,
                    date_joined DATE NOT NULL
                )
                """;
            
            stmt.execute(createTableSQL);
            
            // Clear existing data
            stmt.execute("DELETE FROM employees");
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to setup test database", e);
        }
    }
    
    /**
     * Cleanup test database
     */
    private static void cleanupTestDatabase() throws Exception {
        try (Connection connection = DBConnection.getConnection();
             Statement stmt = connection.createStatement()) {
            
            stmt.execute("DELETE FROM employees");
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to cleanup test database", e);
        }
    }

    @Test
    @Order(1)
    @DisplayName("Test database connection")
    void testDatabaseConnection() {
        assertTrue(DBConnection.testConnection(), "Database connection should be successful");
    }

    @Test
    @Order(2)
    @DisplayName("Test add employee")
    void testAddEmployee() throws Exception {
        int empId = employeeDAO.addEmployee(testEmployee);
        
        assertTrue(empId > 0, "Employee ID should be generated");
        testEmployee.setEmpId(empId);
        
        // Verify employee was added
        Optional<Employee> retrievedEmployee = employeeDAO.getEmployeeById(empId);
        assertTrue(retrievedEmployee.isPresent(), "Employee should be found");
        assertEquals(testEmployee.getName(), retrievedEmployee.get().getName(), "Employee name should match");
    }

    @Test
    @Order(3)
    @DisplayName("Test get employee by ID")
    void testGetEmployeeById() throws Exception {
        Optional<Employee> employee = employeeDAO.getEmployeeById(testEmployee.getEmpId());
        
        assertTrue(employee.isPresent(), "Employee should be found");
        assertEquals(testEmployee.getName(), employee.get().getName(), "Employee name should match");
        assertEquals(testEmployee.getDepartment(), employee.get().getDepartment(), "Department should match");
        assertEquals(testEmployee.getRole(), employee.get().getRole(), "Role should match");
        assertEquals(testEmployee.getSalary(), employee.get().getSalary(), "Salary should match");
        assertEquals(testEmployee.getEmail(), employee.get().getEmail(), "Email should match");
        assertEquals(testEmployee.getPhone(), employee.get().getPhone(), "Phone should match");
        assertEquals(testEmployee.getDateJoined(), employee.get().getDateJoined(), "Date joined should match");
    }

    @Test
    @Order(4)
    @DisplayName("Test get employee by invalid ID")
    void testGetEmployeeByInvalidId() throws Exception {
        Optional<Employee> employee = employeeDAO.getEmployeeById(99999);
        
        assertFalse(employee.isPresent(), "Employee should not be found");
    }

    @Test
    @Order(5)
    @DisplayName("Test get all employees")
    void testGetAllEmployees() throws Exception {
        // Add another employee
        Employee secondEmployee = new Employee(
            "Jane Smith",
            "HR",
            "Manager",
            new BigDecimal("60000.00"),
            "jane.smith@company.com",
            "0987654321",
            LocalDate.of(2023, 2, 20)
        );
        
        int secondEmpId = employeeDAO.addEmployee(secondEmployee);
        secondEmployee.setEmpId(secondEmpId);
        
        List<Employee> employees = employeeDAO.getAllEmployees();
        
        assertNotNull(employees, "Employee list should not be null");
        assertTrue(employees.size() >= 2, "Should have at least 2 employees");
        
        // Verify both employees are in the list
        boolean foundFirst = employees.stream().anyMatch(e -> e.getEmpId() == testEmployee.getEmpId());
        boolean foundSecond = employees.stream().anyMatch(e -> e.getEmpId() == secondEmpId);
        
        assertTrue(foundFirst, "First employee should be in the list");
        assertTrue(foundSecond, "Second employee should be in the list");
    }

    @Test
    @Order(6)
    @DisplayName("Test update employee")
    void testUpdateEmployee() throws Exception {
        // Update employee details
        testEmployee.setName("John Updated Doe");
        testEmployee.setSalary(new BigDecimal("55000.00"));
        
        boolean success = employeeDAO.updateEmployee(testEmployee);
        
        assertTrue(success, "Update should be successful");
        
        // Verify update
        Optional<Employee> updatedEmployee = employeeDAO.getEmployeeById(testEmployee.getEmpId());
        assertTrue(updatedEmployee.isPresent(), "Updated employee should be found");
        assertEquals("John Updated Doe", updatedEmployee.get().getName(), "Name should be updated");
        assertEquals(new BigDecimal("55000.00"), updatedEmployee.get().getSalary(), "Salary should be updated");
    }

    @Test
    @Order(7)
    @DisplayName("Test search employees by name")
    void testSearchEmployeesByName() throws Exception {
        List<Employee> employees = employeeDAO.searchEmployeesByName("John");
        
        assertNotNull(employees, "Search results should not be null");
        assertTrue(employees.size() > 0, "Should find at least one employee with 'John' in name");
        
        // Verify search results contain "John"
        boolean allContainJohn = employees.stream()
            .allMatch(e -> e.getName().toLowerCase().contains("john"));
        assertTrue(allContainJohn, "All search results should contain 'John' in name");
    }

    @Test
    @Order(8)
    @DisplayName("Test search employees by non-existent name")
    void testSearchEmployeesByNonExistentName() throws Exception {
        List<Employee> employees = employeeDAO.searchEmployeesByName("NonExistentName");
        
        assertNotNull(employees, "Search results should not be null");
        assertEquals(0, employees.size(), "Should find no employees with non-existent name");
    }

    @Test
    @Order(9)
    @DisplayName("Test delete employee")
    void testDeleteEmployee() throws Exception {
        boolean success = employeeDAO.deleteEmployee(testEmployee.getEmpId());
        
        assertTrue(success, "Delete should be successful");
        
        // Verify employee is deleted
        Optional<Employee> deletedEmployee = employeeDAO.getEmployeeById(testEmployee.getEmpId());
        assertFalse(deletedEmployee.isPresent(), "Employee should not be found after deletion");
    }

    @Test
    @Order(10)
    @DisplayName("Test delete non-existent employee")
    void testDeleteNonExistentEmployee() throws Exception {
        boolean success = employeeDAO.deleteEmployee(99999);
        
        assertFalse(success, "Delete should fail for non-existent employee");
    }

    @Test
    @DisplayName("Test add employee with invalid data")
    void testAddEmployeeWithInvalidData() {
        Employee invalidEmployee = new Employee(
            "", // Invalid empty name
            "IT",
            "Developer",
            new BigDecimal("50000.00"),
            "invalid-email", // Invalid email
            "123", // Invalid phone
            LocalDate.of(2023, 1, 15)
        );
        
        assertThrows(IllegalArgumentException.class, () -> {
            employeeDAO.addEmployee(invalidEmployee);
        }, "Should throw IllegalArgumentException for invalid data");
    }

    @Test
    @DisplayName("Test add employee with null data")
    void testAddEmployeeWithNullData() {
        assertThrows(IllegalArgumentException.class, () -> {
            employeeDAO.addEmployee(null);
        }, "Should throw IllegalArgumentException for null employee");
    }

    @Test
    @DisplayName("Test get employee by invalid ID (negative)")
    void testGetEmployeeByNegativeId() {
        assertThrows(IllegalArgumentException.class, () -> {
            employeeDAO.getEmployeeById(-1);
        }, "Should throw IllegalArgumentException for negative ID");
    }

    @Test
    @DisplayName("Test delete employee by invalid ID (negative)")
    void testDeleteEmployeeByNegativeId() {
        assertThrows(IllegalArgumentException.class, () -> {
            employeeDAO.deleteEmployee(-1);
        }, "Should throw IllegalArgumentException for negative ID");
    }
}
