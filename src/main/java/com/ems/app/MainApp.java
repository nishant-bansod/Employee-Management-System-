package com.ems.app;

import com.ems.dao.EmployeeDAO;
import com.ems.dao.UserDAO;
import com.ems.model.Employee;
import com.ems.model.User;
import com.ems.service.ReportService;
import com.ems.service.SalaryService;
import com.ems.util.DBConnection;
import com.ems.util.ValidationUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Main application class for Employee Management System.
 * Provides console-based interface for all system operations.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class MainApp {
    private static final Logger logger = LogManager.getLogger(MainApp.class);
    
    private final Scanner scanner;
    private final EmployeeDAO employeeDAO;
    private final SalaryService salaryService;
    private final ReportService reportService;
    private User currentUser;
    
    public MainApp() {
        this.scanner = new Scanner(System.in);
        this.employeeDAO = new EmployeeDAO();
        this.salaryService = new SalaryService();
        this.reportService = new ReportService();
    }

    /**
     * Main method - entry point of the application
     */
    public static void main(String[] args) {
        logger.info("Starting Employee Management System...");
        
        MainApp app = new MainApp();
        
        try {
            // Test database connection
            if (!DBConnection.testConnection()) {
                System.out.println("ERROR: Cannot connect to database. Please check your configuration.");
                logger.error("Database connection failed");
                return;
            }
            
            System.out.println("==========================================");
            System.out.println("    EMPLOYEE MANAGEMENT SYSTEM");
            System.out.println("==========================================");
            
            app.run();
            
        } catch (Exception e) {
            logger.error("Application error", e);
            System.out.println("An error occurred: " + e.getMessage());
        } finally {
            app.cleanup();
        }
    }

    /**
     * Main application loop
     */
    private void run() {
        while (true) {
            if (currentUser == null) {
                loginMenu();
            } else {
                mainMenu();
            }
        }
    }

    /**
     * Login menu
     */
    private void loginMenu() {
        System.out.println("\n=== LOGIN ===");
        System.out.println("1. Login as Admin");
        System.out.println("2. Login as Manager");
        System.out.println("3. Login as Employee");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                loginAsUser(User.UserRole.ADMIN);
                break;
            case 2:
                loginAsUser(User.UserRole.MANAGER);
                break;
            case 3:
                loginAsUser(User.UserRole.EMPLOYEE);
                break;
            case 4:
                System.out.println("Goodbye!");
                System.exit(0);
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Simulate login for different user roles
     */
    private void loginAsUser(User.UserRole role) {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        // Authenticate against database
        UserDAO userDAO = new UserDAO();
        Optional<User> authenticatedUser = userDAO.authenticateUser(username, password);
        
        if (authenticatedUser.isPresent()) {
            User user = authenticatedUser.get();
            // Check if user role matches the selected role
            if (user.getRole() == role) {
                currentUser = user;
                System.out.println("Login successful! Welcome, " + username);
                logger.info("User logged in: {} with role: {}", username, role);
            } else {
                System.out.println("Access denied. You don't have permission for this role.");
            }
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }

    /**
     * Main menu based on user role
     */
    private void mainMenu() {
        System.out.println("\n=== MAIN MENU ===");
        System.out.println("Current User: " + currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        
        if (currentUser.isAdmin()) {
            adminMenu();
        } else if (currentUser.isManager()) {
            managerMenu();
        } else {
            employeeMenu();
        }
    }

    /**
     * Admin menu with full access
     */
    private void adminMenu() {
        System.out.println("\n=== ADMIN MENU ===");
        System.out.println("1. Add Employee");
        System.out.println("2. Update Employee");
        System.out.println("3. Delete Employee");
        System.out.println("4. View All Employees");
        System.out.println("5. Search Employees");
        System.out.println("6. Create User Account");
        System.out.println("7. Generate Reports");
        System.out.println("8. Generate Payslips");
        System.out.println("9. Logout");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                addEmployee();
                break;
            case 2:
                updateEmployee();
                break;
            case 3:
                deleteEmployee();
                break;
            case 4:
                viewAllEmployees();
                break;
            case 5:
                searchEmployees();
                break;
            case 6:
                createUserAccount();
                break;
            case 7:
                generateReports();
                break;
            case 8:
                generatePayslips();
                break;
            case 9:
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Manager menu with limited access
     */
    private void managerMenu() {
        System.out.println("\n=== MANAGER MENU ===");
        System.out.println("1. View All Employees");
        System.out.println("2. Search Employees");
        System.out.println("3. View Department Reports");
        System.out.println("4. Generate Payslips");
        System.out.println("5. Logout");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                viewAllEmployees();
                break;
            case 2:
                searchEmployees();
                break;
            case 3:
                generateReports();
                break;
            case 4:
                generatePayslips();
                break;
            case 5:
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Employee menu with minimal access
     */
    private void employeeMenu() {
        System.out.println("\n=== EMPLOYEE MENU ===");
        System.out.println("1. View My Details");
        System.out.println("2. Logout");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                viewMyDetails();
                break;
            case 2:
                logout();
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Add new employee
     */
    private void addEmployee() {
        try {
            System.out.println("\n=== ADD EMPLOYEE ===");
            
            Employee employee = getEmployeeInput();
            
            int empId = employeeDAO.addEmployee(employee);
            System.out.println("Employee added successfully with ID: " + empId);
            
        } catch (Exception e) {
            logger.error("Error adding employee", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Update existing employee
     */
    private void updateEmployee() {
        try {
            System.out.println("\n=== UPDATE EMPLOYEE ===");
            System.out.print("Enter Employee ID to update: ");
            int empId = getIntInput();
            
            Optional<Employee> existingEmployee = employeeDAO.getEmployeeById(empId);
            if (existingEmployee.isEmpty()) {
                System.out.println("Employee not found with ID: " + empId);
                return;
            }
            
            Employee employee = getEmployeeInput();
            employee.setEmpId(empId);
            
            boolean success = employeeDAO.updateEmployee(employee);
            if (success) {
                System.out.println("Employee updated successfully");
            } else {
                System.out.println("Failed to update employee");
            }
            
        } catch (Exception e) {
            logger.error("Error updating employee", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Delete employee
     */
    private void deleteEmployee() {
        try {
            System.out.println("\n=== DELETE EMPLOYEE ===");
            System.out.print("Enter Employee ID to delete: ");
            int empId = getIntInput();
            
            System.out.print("Are you sure you want to delete this employee? (y/n): ");
            String confirm = scanner.nextLine();
            
            if ("y".equalsIgnoreCase(confirm)) {
                boolean success = employeeDAO.deleteEmployee(empId);
                if (success) {
                    System.out.println("Employee deleted successfully");
                } else {
                    System.out.println("Employee not found or deletion failed");
                }
            } else {
                System.out.println("Deletion cancelled");
            }
            
        } catch (Exception e) {
            logger.error("Error deleting employee", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * View all employees
     */
    private void viewAllEmployees() {
        try {
            System.out.println("\n=== ALL EMPLOYEES ===");
            List<Employee> employees = employeeDAO.getAllEmployees();
            
            if (employees.isEmpty()) {
                System.out.println("No employees found");
                return;
            }
            
            System.out.printf("%-5s %-20s %-15s %-15s %-12s %-25s %-15s%n",
                "ID", "Name", "Department", "Role", "Salary", "Email", "Phone");
            System.out.println("=".repeat(100));
            
            for (Employee emp : employees) {
                System.out.printf("%-5d %-20s %-15s %-15s $%-11.2f %-25s %-15s%n",
                    emp.getEmpId(), emp.getName(), emp.getDepartment(), emp.getRole(),
                    emp.getSalary(), emp.getEmail(), emp.getPhone());
            }
            
        } catch (Exception e) {
            logger.error("Error viewing employees", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Search employees
     */
    private void searchEmployees() {
        System.out.println("\n=== SEARCH EMPLOYEES ===");
        System.out.println("1. Search by Name");
        System.out.println("2. Back to Main Menu");
        System.out.print("Enter your choice: ");
        
        int choice = getIntInput();
        
        switch (choice) {
            case 1:
                searchByName();
                break;
            case 2:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Search employees by name
     */
    private void searchByName() {
        try {
            System.out.print("Enter name to search: ");
            String name = scanner.nextLine();
            
            List<Employee> employees = employeeDAO.searchEmployeesByName(name);
            
            if (employees.isEmpty()) {
                System.out.println("No employees found matching: " + name);
                return;
            }
            
            System.out.println("\nSearch Results:");
            System.out.printf("%-5s %-20s %-15s %-15s %-12s%n",
                "ID", "Name", "Department", "Role", "Salary");
            System.out.println("=".repeat(70));
            
            for (Employee emp : employees) {
                System.out.printf("%-5d %-20s %-15s %-15s $%-11.2f%n",
                    emp.getEmpId(), emp.getName(), emp.getDepartment(), emp.getRole(), emp.getSalary());
            }
            
        } catch (Exception e) {
            logger.error("Error searching employees", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Generate reports
     */
    private void generateReports() {
        try {
            System.out.println("\n=== GENERATE REPORTS ===");
            System.out.print("Enter output directory path: ");
            String outputPath = scanner.nextLine();
            
            File outputDir = new File(outputPath);
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }
            
            List<Employee> employees = employeeDAO.getAllEmployees();
            if (employees.isEmpty()) {
                System.out.println("No employees found to generate reports");
                return;
            }
            
            System.out.println("Generating reports...");
            List<String> reportFiles = reportService.generateAllReports(employees, outputPath).get();
            
            System.out.println("Reports generated successfully:");
            for (String file : reportFiles) {
                System.out.println("  - " + file);
            }
            
        } catch (Exception e) {
            logger.error("Error generating reports", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Create user account for an employee
     */
    private void createUserAccount() {
        try {
            System.out.println("\n=== CREATE USER ACCOUNT ===");
            
            // First, show all employees
            List<Employee> employees = employeeDAO.getAllEmployees();
            if (employees.isEmpty()) {
                System.out.println("No employees found. Please add employees first.");
                return;
            }
            
            System.out.println("Available Employees:");
            System.out.printf("%-5s %-20s %-15s %-15s%n", "ID", "Name", "Department", "Role");
            System.out.println("=".repeat(60));
            
            for (Employee emp : employees) {
                System.out.printf("%-5d %-20s %-15s %-15s%n",
                    emp.getEmpId(), emp.getName(), emp.getDepartment(), emp.getRole());
            }
            
            System.out.print("\nEnter Employee ID to create user account for: ");
            int empId = getIntInput();
            
            // Check if employee exists
            Optional<Employee> employee = employeeDAO.getEmployeeById(empId);
            if (employee.isEmpty()) {
                System.out.println("Employee not found with ID: " + empId);
                return;
            }
            
            Employee emp = employee.get();
            
            // Check if user account already exists
            UserDAO userDAO = new UserDAO();
            Optional<User> existingUser = userDAO.getUserByUsername(emp.getName().toLowerCase().replace(" ", "."));
            if (existingUser.isPresent()) {
                System.out.println("User account already exists for this employee.");
                return;
            }
            
            // Get user details
            System.out.print("Enter username (or press Enter for default): ");
            String username = scanner.nextLine().trim();
            if (username.isEmpty()) {
                username = emp.getName().toLowerCase().replace(" ", ".");
            }
            
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            
            System.out.println("Select user role:");
            System.out.println("1. Employee");
            System.out.println("2. Manager");
            System.out.println("3. Admin");
            System.out.print("Enter choice (1-3): ");
            int roleChoice = getIntInput();
            
            User.UserRole role;
            switch (roleChoice) {
                case 1:
                    role = User.UserRole.EMPLOYEE;
                    break;
                case 2:
                    role = User.UserRole.MANAGER;
                    break;
                case 3:
                    role = User.UserRole.ADMIN;
                    break;
                default:
                    System.out.println("Invalid choice. Defaulting to Employee role.");
                    role = User.UserRole.EMPLOYEE;
            }
            
            // Create user account
            User newUser = new User(username, password, role, empId);
            int userId = userDAO.addUser(newUser);
            
            if (userId > 0) {
                System.out.println("User account created successfully!");
                System.out.println("Username: " + username);
                System.out.println("Role: " + role.getDisplayName());
                System.out.println("Employee: " + emp.getName());
                System.out.println("\nLogin credentials:");
                System.out.println("Username: " + username);
                System.out.println("Password: " + password);
            } else {
                System.out.println("Failed to create user account.");
            }
            
        } catch (Exception e) {
            logger.error("Error creating user account", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Generate payslips
     */
    private void generatePayslips() {
        try {
            System.out.println("\n=== GENERATE PAYSLIPS ===");
            System.out.print("Enter output directory path: ");
            String outputPath = scanner.nextLine();
            
            File outputDir = new File(outputPath);
            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }
            
            List<Employee> employees = employeeDAO.getAllEmployees();
            if (employees.isEmpty()) {
                System.out.println("No employees found to generate payslips");
                return;
            }
            
            System.out.println("Generating payslips...");
            List<String> payslipFiles = salaryService.generateBatchPayslips(employees, outputPath).get();
            
            System.out.println("Payslips generated successfully:");
            for (String file : payslipFiles) {
                System.out.println("  - " + file);
            }
            
        } catch (Exception e) {
            logger.error("Error generating payslips", e);
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * View my details (for employees)
     */
    private void viewMyDetails() {
        System.out.println("\n=== MY DETAILS ===");
        System.out.println("This feature would show the current employee's details.");
        System.out.println("Implementation would require employee ID mapping to user account.");
    }



    /**
     * Logout current user
     */
    private void logout() {
        currentUser = null;
        System.out.println("Logged out successfully");
    }

    /**
     * Get employee input from user
     */
    private Employee getEmployeeInput() {
        System.out.print("Enter name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter department: ");
        String department = scanner.nextLine();
        
        System.out.print("Enter role: ");
        String role = scanner.nextLine();
        
        System.out.print("Enter salary: ");
        BigDecimal salary = getBigDecimalInput();
        
        System.out.print("Enter email: ");
        String email = scanner.nextLine();
        
        System.out.print("Enter phone: ");
        String phone = scanner.nextLine();
        
        System.out.print("Enter date joined (yyyy-MM-dd): ");
        LocalDate dateJoined = getDateInput();
        
        return new Employee(name, department, role, salary, email, phone, dateJoined);
    }

    /**
     * Get integer input from user
     */
    private int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    /**
     * Get BigDecimal input from user
     */
    private BigDecimal getBigDecimalInput() {
        while (true) {
            try {
                return new BigDecimal(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    /**
     * Get date input from user
     */
    private LocalDate getDateInput() {
        while (true) {
            try {
                return LocalDate.parse(scanner.nextLine(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (DateTimeParseException e) {
                System.out.print("Please enter a valid date (yyyy-MM-dd): ");
            }
        }
    }

    /**
     * Cleanup resources
     */
    private void cleanup() {
        if (scanner != null) {
            scanner.close();
        }
        if (salaryService != null) {
            salaryService.shutdown();
        }
        if (reportService != null) {
            reportService.shutdown();
        }
        logger.info("Application shutdown completed");
    }
}
