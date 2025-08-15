-- Employee Management System Database Setup Script
-- This script creates the database, tables, and sample data

-- Create database
CREATE DATABASE IF NOT EXISTS ems_db;
USE ems_db;

-- Drop table if exists (for clean setup)
DROP TABLE IF EXISTS employees;

-- Create employees table
CREATE TABLE employees (
    emp_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    role VARCHAR(50) NOT NULL,
    salary DECIMAL(10,2) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15) UNIQUE NOT NULL,
    date_joined DATE NOT NULL,
    
    -- Add indexes for better performance
    INDEX idx_department (department),
    INDEX idx_role (role),
    INDEX idx_email (email),
    INDEX idx_phone (phone),
    INDEX idx_date_joined (date_joined)
);

-- Insert sample employee data
INSERT INTO employees (name, department, role, salary, email, phone, date_joined) VALUES
('John Doe', 'IT', 'Senior Developer', 75000.00, 'john.doe@company.com', '1234567890', '2023-01-15'),
('Jane Smith', 'HR', 'HR Manager', 65000.00, 'jane.smith@company.com', '0987654321', '2023-02-20'),
('Bob Johnson', 'Finance', 'Financial Analyst', 55000.00, 'bob.johnson@company.com', '1122334455', '2023-03-10'),
('Alice Brown', 'Marketing', 'Marketing Specialist', 45000.00, 'alice.brown@company.com', '5566778899', '2023-04-05'),
('Charlie Wilson', 'IT', 'Junior Developer', 45000.00, 'charlie.wilson@company.com', '2233445566', '2023-05-12'),
('Diana Davis', 'Sales', 'Sales Manager', 70000.00, 'diana.davis@company.com', '3344556677', '2023-06-18'),
('Edward Miller', 'Operations', 'Operations Director', 85000.00, 'edward.miller@company.com', '4455667788', '2023-07-22'),
('Fiona Garcia', 'IT', 'QA Engineer', 50000.00, 'fiona.garcia@company.com', '5566778899', '2023-08-30'),
('George Martinez', 'Finance', 'Accountant', 48000.00, 'george.martinez@company.com', '6677889900', '2023-09-14'),
('Helen Taylor', 'Marketing', 'Content Writer', 42000.00, 'helen.taylor@company.com', '7788990011', '2023-10-25');

-- Create additional tables for extended functionality (optional)

-- Departments table
CREATE TABLE IF NOT EXISTS departments (
    dept_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    manager_id INT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (manager_id) REFERENCES employees(emp_id) ON DELETE SET NULL
);

-- Insert department data
INSERT INTO departments (name, description) VALUES
('IT', 'Information Technology Department'),
('HR', 'Human Resources Department'),
('Finance', 'Finance and Accounting Department'),
('Marketing', 'Marketing and Communications Department'),
('Sales', 'Sales and Business Development Department'),
('Operations', 'Operations and Administration Department');

-- Users table for authentication (optional)
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'MANAGER', 'EMPLOYEE') NOT NULL,
    emp_id INT,
    is_active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id) ON DELETE CASCADE
);

-- Insert sample users (passwords should be hashed in production)
INSERT INTO users (username, password, role, emp_id) VALUES
('admin', 'admin123', 'ADMIN', 1),
('jane.smith', 'password123', 'MANAGER', 2),
('bob.johnson', 'password123', 'EMPLOYEE', 3),
('alice.brown', 'password123', 'EMPLOYEE', 4);

-- Salary history table for tracking changes (optional)
CREATE TABLE IF NOT EXISTS salary_history (
    history_id INT PRIMARY KEY AUTO_INCREMENT,
    emp_id INT NOT NULL,
    old_salary DECIMAL(10,2),
    new_salary DECIMAL(10,2) NOT NULL,
    change_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    change_reason VARCHAR(255),
    
    FOREIGN KEY (emp_id) REFERENCES employees(emp_id) ON DELETE CASCADE
);

-- Create views for common queries
CREATE OR REPLACE VIEW employee_summary AS
SELECT 
    emp_id,
    name,
    department,
    role,
    salary,
    email,
    date_joined,
    DATEDIFF(CURRENT_DATE, date_joined) as days_employed
FROM employees
ORDER BY emp_id;

CREATE OR REPLACE VIEW department_summary AS
SELECT 
    department,
    COUNT(*) as employee_count,
    AVG(salary) as avg_salary,
    MIN(salary) as min_salary,
    MAX(salary) as max_salary,
    SUM(salary) as total_salary
FROM employees
GROUP BY department
ORDER BY department;

-- Create stored procedures for common operations

DELIMITER //

-- Procedure to get employees by department
CREATE PROCEDURE GetEmployeesByDepartment(IN dept_name VARCHAR(50))
BEGIN
    SELECT * FROM employees 
    WHERE department = dept_name 
    ORDER BY name;
END //

-- Procedure to get salary statistics
CREATE PROCEDURE GetSalaryStatistics()
BEGIN
    SELECT 
        COUNT(*) as total_employees,
        AVG(salary) as average_salary,
        MIN(salary) as minimum_salary,
        MAX(salary) as maximum_salary,
        SUM(salary) as total_payroll
    FROM employees;
END //

-- Procedure to update employee salary with history tracking
CREATE PROCEDURE UpdateEmployeeSalary(
    IN emp_id_param INT,
    IN new_salary DECIMAL(10,2),
    IN reason VARCHAR(255)
)
BEGIN
    DECLARE old_salary DECIMAL(10,2);
    
    -- Get current salary
    SELECT salary INTO old_salary FROM employees WHERE emp_id = emp_id_param;
    
    -- Update salary
    UPDATE employees SET salary = new_salary WHERE emp_id = emp_id_param;
    
    -- Record in history
    INSERT INTO salary_history (emp_id, old_salary, new_salary, change_reason)
    VALUES (emp_id_param, old_salary, new_salary, reason);
    
    SELECT 'Salary updated successfully' as message;
END //

DELIMITER ;

-- Grant permissions (adjust as needed)
-- GRANT ALL PRIVILEGES ON ems_db.* TO 'your_username'@'localhost';
-- FLUSH PRIVILEGES;

-- Display setup completion message
SELECT 'Employee Management System database setup completed successfully!' as status;

-- Show sample data
SELECT 'Sample employees:' as info;
SELECT emp_id, name, department, role, salary FROM employees LIMIT 5;

SELECT 'Department summary:' as info;
SELECT * FROM department_summary;
