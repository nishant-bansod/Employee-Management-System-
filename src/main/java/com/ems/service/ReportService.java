package com.ems.service;

import com.ems.model.Employee;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Service class for generating various reports including payroll reports,
 * department reports, and employee statistics. Supports multithreading and
 * file export in multiple formats.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class ReportService {
    private static final Logger logger = LogManager.getLogger(ReportService.class);
    
    private final ExecutorService executorService;
    private final SalaryService salaryService;
    
    public ReportService() {
        this.executorService = Executors.newFixedThreadPool(4);
        this.salaryService = new SalaryService();
    }

    /**
     * Generate monthly payroll report
     * 
     * @param employees List of employees
     * @param outputPath Output directory path
     * @return CompletableFuture for async processing
     */
    public CompletableFuture<String> generateMonthlyPayrollReport(List<Employee> employees, 
                                                                 String outputPath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String fileName = String.format("payroll_report_%s.txt", 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")));
                String fullPath = outputPath + File.separator + fileName;
                
                try (PrintWriter writer = new PrintWriter(new FileWriter(fullPath))) {
                    writer.println("==========================================");
                    writer.println("           MONTHLY PAYROLL REPORT");
                    writer.println("==========================================");
                    writer.println("Report Date: " + LocalDate.now());
                    writer.println("Total Employees: " + employees.size());
                    writer.println("==========================================");
                    
                    BigDecimal totalBasicSalary = BigDecimal.ZERO;
                    BigDecimal totalAllowances = BigDecimal.ZERO;
                    BigDecimal totalDeductions = BigDecimal.ZERO;
                    BigDecimal totalTax = BigDecimal.ZERO;
                    BigDecimal totalNetSalary = BigDecimal.ZERO;
                    
                    for (Employee employee : employees) {
                        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(employee);
                        
                        writer.printf("Employee ID: %d | Name: %-20s | Net Salary: $%.2f%n",
                            employee.getEmpId(), employee.getName(), details.getNetSalary());
                        
                        totalBasicSalary = totalBasicSalary.add(details.getBasicSalary());
                        totalAllowances = totalAllowances.add(details.getAllowances());
                        totalDeductions = totalDeductions.add(details.getDeductions());
                        totalTax = totalTax.add(details.getTax());
                        totalNetSalary = totalNetSalary.add(details.getNetSalary());
                    }
                    
                    writer.println("==========================================");
                    writer.println("SUMMARY:");
                    writer.printf("Total Basic Salary: $%.2f%n", totalBasicSalary);
                    writer.printf("Total Allowances: $%.2f%n", totalAllowances);
                    writer.printf("Total Deductions: $%.2f%n", totalDeductions);
                    writer.printf("Total Tax: $%.2f%n", totalTax);
                    writer.printf("Total Net Salary: $%.2f%n", totalNetSalary);
                    writer.println("==========================================");
                }
                
                logger.info("Monthly payroll report generated: {}", fullPath);
                return fullPath;
                
            } catch (IOException e) {
                logger.error("Error generating monthly payroll report", e);
                throw new RuntimeException("Failed to generate payroll report", e);
            }
        }, executorService);
    }

    /**
     * Generate department-wise employee report
     * 
     * @param employees List of employees
     * @param outputPath Output directory path
     * @return CompletableFuture for async processing
     */
    public CompletableFuture<String> generateDepartmentReport(List<Employee> employees, 
                                                             String outputPath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String fileName = String.format("department_report_%s.txt", 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
                String fullPath = outputPath + File.separator + fileName;
                
                // Group employees by department
                Map<String, List<Employee>> employeesByDept = employees.stream()
                    .collect(Collectors.groupingBy(Employee::getDepartment));
                
                try (PrintWriter writer = new PrintWriter(new FileWriter(fullPath))) {
                    writer.println("==========================================");
                    writer.println("         DEPARTMENT EMPLOYEE REPORT");
                    writer.println("==========================================");
                    writer.println("Report Date: " + LocalDate.now());
                    writer.println("Total Departments: " + employeesByDept.size());
                    writer.println("==========================================");
                    
                    for (Map.Entry<String, List<Employee>> entry : employeesByDept.entrySet()) {
                        String department = entry.getKey();
                        List<Employee> deptEmployees = entry.getValue();
                        
                        writer.println("DEPARTMENT: " + department);
                        writer.println("Employee Count: " + deptEmployees.size());
                        writer.println("------------------------------------------");
                        
                        BigDecimal deptTotalSalary = BigDecimal.ZERO;
                        for (Employee employee : deptEmployees) {
                            writer.printf("  ID: %d | Name: %-20s | Role: %-15s | Salary: $%.2f%n",
                                employee.getEmpId(), employee.getName(), 
                                employee.getRole(), employee.getSalary());
                            deptTotalSalary = deptTotalSalary.add(employee.getSalary());
                        }
                        
                        writer.printf("Department Total Salary: $%.2f%n", deptTotalSalary);
                        writer.println("==========================================");
                    }
                }
                
                logger.info("Department report generated: {}", fullPath);
                return fullPath;
                
            } catch (IOException e) {
                logger.error("Error generating department report", e);
                throw new RuntimeException("Failed to generate department report", e);
            }
        }, executorService);
    }

    /**
     * Generate employee statistics report
     * 
     * @param employees List of employees
     * @param outputPath Output directory path
     * @return CompletableFuture for async processing
     */
    public CompletableFuture<String> generateStatisticsReport(List<Employee> employees, 
                                                             String outputPath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String fileName = String.format("statistics_report_%s.txt", 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
                String fullPath = outputPath + File.separator + fileName;
                
                try (PrintWriter writer = new PrintWriter(new FileWriter(fullPath))) {
                    writer.println("==========================================");
                    writer.println("           EMPLOYEE STATISTICS REPORT");
                    writer.println("==========================================");
                    writer.println("Report Date: " + LocalDate.now());
                    writer.println("==========================================");
                    
                    // Basic statistics
                    writer.println("BASIC STATISTICS:");
                    writer.println("Total Employees: " + employees.size());
                    
                    // Department statistics
                    Map<String, Long> deptCounts = employees.stream()
                        .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));
                    writer.println("Departments: " + deptCounts.size());
                    
                    // Role statistics
                    Map<String, Long> roleCounts = employees.stream()
                        .collect(Collectors.groupingBy(Employee::getRole, Collectors.counting()));
                    writer.println("Roles: " + roleCounts.size());
                    
                    // Salary statistics
                    List<BigDecimal> salaries = employees.stream()
                        .map(Employee::getSalary)
                        .sorted()
                        .toList();
                    
                    if (!salaries.isEmpty()) {
                        BigDecimal minSalary = salaries.get(0);
                        BigDecimal maxSalary = salaries.get(salaries.size() - 1);
                        BigDecimal avgSalary = salaries.stream()
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(salaries.size()), 2, BigDecimal.ROUND_HALF_UP);
                        
                        writer.printf("Minimum Salary: $%.2f%n", minSalary);
                        writer.printf("Maximum Salary: $%.2f%n", maxSalary);
                        writer.printf("Average Salary: $%.2f%n", avgSalary);
                    }
                    
                    writer.println("==========================================");
                    writer.println("DEPARTMENT BREAKDOWN:");
                    for (Map.Entry<String, Long> entry : deptCounts.entrySet()) {
                        writer.printf("%s: %d employees%n", entry.getKey(), entry.getValue());
                    }
                    
                    writer.println("==========================================");
                    writer.println("ROLE BREAKDOWN:");
                    for (Map.Entry<String, Long> entry : roleCounts.entrySet()) {
                        writer.printf("%s: %d employees%n", entry.getKey(), entry.getValue());
                    }
                    writer.println("==========================================");
                }
                
                logger.info("Statistics report generated: {}", fullPath);
                return fullPath;
                
            } catch (IOException e) {
                logger.error("Error generating statistics report", e);
                throw new RuntimeException("Failed to generate statistics report", e);
            }
        }, executorService);
    }

    /**
     * Export employee data to CSV format
     * 
     * @param employees List of employees
     * @param outputPath Output directory path
     * @return CompletableFuture for async processing
     */
    public CompletableFuture<String> exportToCSV(List<Employee> employees, String outputPath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String fileName = String.format("employees_export_%s.csv", 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")));
                String fullPath = outputPath + File.separator + fileName;
                
                try (PrintWriter writer = new PrintWriter(new FileWriter(fullPath))) {
                    // Header
                    writer.println("Employee ID,Name,Department,Role,Salary,Email,Phone,Date Joined");
                    
                    // Data rows
                    for (Employee employee : employees) {
                        writer.printf("%d,%s,%s,%s,%.2f,%s,%s,%s%n",
                            employee.getEmpId(),
                            employee.getName(),
                            employee.getDepartment(),
                            employee.getRole(),
                            employee.getSalary(),
                            employee.getEmail(),
                            employee.getPhone(),
                            employee.getDateJoined()
                        );
                    }
                }
                
                logger.info("CSV export completed: {}", fullPath);
                return fullPath;
                
            } catch (IOException e) {
                logger.error("Error exporting to CSV", e);
                throw new RuntimeException("Failed to export to CSV", e);
            }
        }, executorService);
    }

    /**
     * Generate all reports asynchronously
     * 
     * @param employees List of employees
     * @param outputPath Output directory path
     * @return CompletableFuture for batch report generation
     */
    public CompletableFuture<List<String>> generateAllReports(List<Employee> employees, 
                                                             String outputPath) {
        CompletableFuture<String> payrollReport = generateMonthlyPayrollReport(employees, outputPath);
        CompletableFuture<String> deptReport = generateDepartmentReport(employees, outputPath);
        CompletableFuture<String> statsReport = generateStatisticsReport(employees, outputPath);
        CompletableFuture<String> csvExport = exportToCSV(employees, outputPath);
        
        return CompletableFuture.allOf(payrollReport, deptReport, statsReport, csvExport)
            .thenApply(v -> List.of(
                payrollReport.join(),
                deptReport.join(),
                statsReport.join(),
                csvExport.join()
            ));
    }

    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        executorService.shutdown();
        salaryService.shutdown();
        logger.info("ReportService executor service shutdown");
    }
}
