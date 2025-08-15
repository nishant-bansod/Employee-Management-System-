package com.ems.dao;

import com.ems.model.Employee;
import com.ems.util.DBConnection;
import com.ems.util.ValidationUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Employee entity.
 * Provides CRUD operations for employee management using JDBC.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class EmployeeDAO {
    private static final Logger logger = LogManager.getLogger(EmployeeDAO.class);

    // SQL Queries
    private static final String INSERT_EMPLOYEE = 
        "INSERT INTO employees (name, department, role, salary, email, phone, date_joined) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";
    
    private static final String SELECT_ALL_EMPLOYEES = 
        "SELECT emp_id, name, department, role, salary, email, phone, date_joined " +
        "FROM employees ORDER BY emp_id";
    
    private static final String SELECT_EMPLOYEE_BY_ID = 
        "SELECT emp_id, name, department, role, salary, email, phone, date_joined " +
        "FROM employees WHERE emp_id = ?";
    
    private static final String UPDATE_EMPLOYEE = 
        "UPDATE employees SET name = ?, department = ?, role = ?, salary = ?, " +
        "email = ?, phone = ?, date_joined = ? WHERE emp_id = ?";
    
    private static final String DELETE_EMPLOYEE = 
        "DELETE FROM employees WHERE emp_id = ?";
    
    private static final String SEARCH_EMPLOYEES_BY_NAME = 
        "SELECT emp_id, name, department, role, salary, email, phone, date_joined " +
        "FROM employees WHERE name LIKE ? ORDER BY name";

    /**
     * Add a new employee to the database
     */
    public int addEmployee(Employee employee) throws SQLException {
        logger.info("Adding new employee: {}", employee.getName());
        
        validateEmployee(employee);
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(INSERT_EMPLOYEE, 
                                                                 Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getDepartment());
            pstmt.setString(3, employee.getRole());
            pstmt.setBigDecimal(4, employee.getSalary());
            pstmt.setString(5, employee.getEmail());
            pstmt.setString(6, employee.getPhone());
            pstmt.setDate(7, Date.valueOf(employee.getDateJoined()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating employee failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int empId = generatedKeys.getInt(1);
                    logger.info("Employee added successfully with ID: {}", empId);
                    return empId;
                } else {
                    throw new SQLException("Creating employee failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            logger.error("Error adding employee: {}", employee.getName(), e);
            throw e;
        }
    }

    /**
     * Get all employees from the database
     */
    public List<Employee> getAllEmployees() throws SQLException {
        logger.info("Retrieving all employees");
        
        List<Employee> employees = new ArrayList<>();
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(SELECT_ALL_EMPLOYEES);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all employees", e);
            throw e;
        }
        
        logger.info("Retrieved {} employees", employees.size());
        return employees;
    }

    /**
     * Get employee by ID
     */
    public Optional<Employee> getEmployeeById(int empId) throws SQLException {
        logger.info("Retrieving employee with ID: {}", empId);
        
        if (!ValidationUtil.isValidEmployeeId(empId)) {
            throw new IllegalArgumentException("Invalid employee ID: " + empId);
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(SELECT_EMPLOYEE_BY_ID)) {
            
            pstmt.setInt(1, empId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Employee employee = mapResultSetToEmployee(rs);
                    logger.info("Employee found: {}", employee.getName());
                    return Optional.of(employee);
                } else {
                    logger.info("Employee not found with ID: {}", empId);
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving employee with ID: {}", empId, e);
            throw e;
        }
    }

    /**
     * Update employee information
     */
    public boolean updateEmployee(Employee employee) throws SQLException {
        logger.info("Updating employee with ID: {}", employee.getEmpId());
        
        validateEmployee(employee);
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(UPDATE_EMPLOYEE)) {
            
            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getDepartment());
            pstmt.setString(3, employee.getRole());
            pstmt.setBigDecimal(4, employee.getSalary());
            pstmt.setString(5, employee.getEmail());
            pstmt.setString(6, employee.getPhone());
            pstmt.setDate(7, Date.valueOf(employee.getDateJoined()));
            pstmt.setInt(8, employee.getEmpId());
            
            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Employee updated successfully: {}", employee.getName());
            } else {
                logger.warn("No employee found to update with ID: {}", employee.getEmpId());
            }
            
            return success;
        } catch (SQLException e) {
            logger.error("Error updating employee with ID: {}", employee.getEmpId(), e);
            throw e;
        }
    }

    /**
     * Delete employee by ID
     */
    public boolean deleteEmployee(int empId) throws SQLException {
        logger.info("Deleting employee with ID: {}", empId);
        
        if (!ValidationUtil.isValidEmployeeId(empId)) {
            throw new IllegalArgumentException("Invalid employee ID: " + empId);
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(DELETE_EMPLOYEE)) {
            
            pstmt.setInt(1, empId);
            
            int affectedRows = pstmt.executeUpdate();
            boolean success = affectedRows > 0;
            
            if (success) {
                logger.info("Employee deleted successfully with ID: {}", empId);
            } else {
                logger.warn("No employee found to delete with ID: {}", empId);
            }
            
            return success;
        } catch (SQLException e) {
            logger.error("Error deleting employee with ID: {}", empId, e);
            throw e;
        }
    }

    /**
     * Search employees by name (partial match)
     */
    public List<Employee> searchEmployeesByName(String name) throws SQLException {
        logger.info("Searching employees by name: {}", name);
        
        if (ValidationUtil.isNullOrEmpty(name)) {
            return new ArrayList<>();
        }
        
        List<Employee> employees = new ArrayList<>();
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(SEARCH_EMPLOYEES_BY_NAME)) {
            
            pstmt.setString(1, "%" + name.trim() + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    employees.add(mapResultSetToEmployee(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error searching employees by name: {}", name, e);
            throw e;
        }
        
        logger.info("Found {} employees matching name: {}", employees.size(), name);
        return employees;
    }

    /**
     * Map ResultSet to Employee object
     */
    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();
        employee.setEmpId(rs.getInt("emp_id"));
        employee.setName(rs.getString("name"));
        employee.setDepartment(rs.getString("department"));
        employee.setRole(rs.getString("role"));
        employee.setSalary(rs.getBigDecimal("salary"));
        employee.setEmail(rs.getString("email"));
        employee.setPhone(rs.getString("phone"));
        employee.setDateJoined(rs.getDate("date_joined").toLocalDate());
        return employee;
    }

    /**
     * Validate employee data
     */
    private void validateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        
        if (!ValidationUtil.isValidName(employee.getName())) {
            throw new IllegalArgumentException(ValidationUtil.getNameErrorMessage(employee.getName()));
        }
        
        if (!ValidationUtil.isValidEmail(employee.getEmail())) {
            throw new IllegalArgumentException(ValidationUtil.getEmailErrorMessage(employee.getEmail()));
        }
        
        if (!ValidationUtil.isValidPhone(employee.getPhone())) {
            throw new IllegalArgumentException(ValidationUtil.getPhoneErrorMessage(employee.getPhone()));
        }
        
        if (!ValidationUtil.isValidSalary(employee.getSalary())) {
            throw new IllegalArgumentException(ValidationUtil.getSalaryErrorMessage(employee.getSalary()));
        }
        
        if (!ValidationUtil.isValidDepartment(employee.getDepartment())) {
            throw new IllegalArgumentException("Invalid department");
        }
        
        if (!ValidationUtil.isValidRole(employee.getRole())) {
            throw new IllegalArgumentException("Invalid role");
        }
        
        if (!ValidationUtil.isValidDateJoined(employee.getDateJoined())) {
            throw new IllegalArgumentException("Invalid date joined");
        }
    }
}
