package com.ems.service;

import com.ems.model.Employee;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service class for salary management including calculations, tax computation,
 * and payslip generation. Supports multithreading for batch processing.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class SalaryService {
    private static final Logger logger = LogManager.getLogger(SalaryService.class);
    
    // Tax rates and constants
    private static final BigDecimal TAX_RATE_10 = new BigDecimal("0.10");
    private static final BigDecimal TAX_RATE_20 = new BigDecimal("0.20");
    private static final BigDecimal TAX_RATE_30 = new BigDecimal("0.30");
    
    private static final BigDecimal TAX_BRACKET_1 = new BigDecimal("50000");
    private static final BigDecimal TAX_BRACKET_2 = new BigDecimal("100000");
    
    private static final BigDecimal ALLOWANCE_RATE = new BigDecimal("0.15"); // 15% of basic salary
    private static final BigDecimal DEDUCTION_RATE = new BigDecimal("0.05"); // 5% of basic salary
    
    private final ExecutorService executorService;
    
    public SalaryService() {
        this.executorService = Executors.newFixedThreadPool(4);
    }

    /**
     * Calculate net salary for an employee
     * 
     * @param employee Employee for salary calculation
     * @return SalaryDetails object containing breakdown
     */
    public SalaryDetails calculateNetSalary(Employee employee) {
        logger.info("Calculating salary for employee: {}", employee.getName());
        
        BigDecimal basicSalary = employee.getSalary();
        BigDecimal allowances = calculateAllowances(basicSalary);
        BigDecimal deductions = calculateDeductions(basicSalary);
        BigDecimal taxableIncome = basicSalary.add(allowances).subtract(deductions);
        BigDecimal tax = calculateTax(taxableIncome);
        BigDecimal netSalary = taxableIncome.subtract(tax);
        
        SalaryDetails details = new SalaryDetails(
            basicSalary, allowances, deductions, taxableIncome, tax, netSalary
        );
        
        logger.info("Salary calculated for {}: Net Salary = {}", employee.getName(), netSalary);
        return details;
    }

    /**
     * Calculate allowances (15% of basic salary)
     */
    private BigDecimal calculateAllowances(BigDecimal basicSalary) {
        return basicSalary.multiply(ALLOWANCE_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate deductions (5% of basic salary)
     */
    private BigDecimal calculateDeductions(BigDecimal basicSalary) {
        return basicSalary.multiply(DEDUCTION_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate tax based on income brackets
     */
    private BigDecimal calculateTax(BigDecimal taxableIncome) {
        BigDecimal tax = BigDecimal.ZERO;
        
        if (taxableIncome.compareTo(TAX_BRACKET_1) <= 0) {
            // No tax for income up to 50,000
            tax = BigDecimal.ZERO;
        } else if (taxableIncome.compareTo(TAX_BRACKET_2) <= 0) {
            // 10% tax for income between 50,000 and 100,000
            tax = taxableIncome.subtract(TAX_BRACKET_1).multiply(TAX_RATE_10);
        } else {
            // 10% for first bracket + 20% for second bracket + 30% for remaining
            BigDecimal firstBracketTax = TAX_BRACKET_1.multiply(TAX_RATE_10);
            BigDecimal secondBracketTax = TAX_BRACKET_1.multiply(TAX_RATE_20);
            BigDecimal remainingTax = taxableIncome.subtract(TAX_BRACKET_2).multiply(TAX_RATE_30);
            tax = firstBracketTax.add(secondBracketTax).add(remainingTax);
        }
        
        return tax.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Generate payslip in TXT format
     * 
     * @param employee Employee for payslip
     * @param salaryDetails Salary breakdown
     * @param outputPath Output file path
     * @return CompletableFuture for async processing
     */
    public CompletableFuture<String> generatePayslipTXT(Employee employee, 
                                                       SalaryDetails salaryDetails, 
                                                       String outputPath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String fileName = String.format("payslip_%d_%s.txt", 
                    employee.getEmpId(), 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")));
                String fullPath = outputPath + File.separator + fileName;
                
                try (PrintWriter writer = new PrintWriter(new FileWriter(fullPath))) {
                    writer.println("==========================================");
                    writer.println("                PAYSLIP");
                    writer.println("==========================================");
                    writer.println("Employee ID: " + employee.getEmpId());
                    writer.println("Name: " + employee.getName());
                    writer.println("Department: " + employee.getDepartment());
                    writer.println("Role: " + employee.getRole());
                    writer.println("Month: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")));
                    writer.println("Date Generated: " + LocalDate.now());
                    writer.println("==========================================");
                    writer.println("EARNINGS:");
                    writer.println("  Basic Salary: $" + salaryDetails.getBasicSalary());
                    writer.println("  Allowances: $" + salaryDetails.getAllowances());
                    writer.println("  Total Earnings: $" + salaryDetails.getBasicSalary().add(salaryDetails.getAllowances()));
                    writer.println("==========================================");
                    writer.println("DEDUCTIONS:");
                    writer.println("  Standard Deductions: $" + salaryDetails.getDeductions());
                    writer.println("  Tax: $" + salaryDetails.getTax());
                    writer.println("  Total Deductions: $" + salaryDetails.getDeductions().add(salaryDetails.getTax()));
                    writer.println("==========================================");
                    writer.println("NET SALARY: $" + salaryDetails.getNetSalary());
                    writer.println("==========================================");
                }
                
                logger.info("Payslip TXT generated successfully: {}", fullPath);
                return fullPath;
                
            } catch (IOException e) {
                logger.error("Error generating payslip TXT for employee: {}", employee.getName(), e);
                throw new RuntimeException("Failed to generate payslip TXT", e);
            }
        }, executorService);
    }

    /**
     * Generate payslip in CSV format
     * 
     * @param employee Employee for payslip
     * @param salaryDetails Salary breakdown
     * @param outputPath Output file path
     * @return CompletableFuture for async processing
     */
    public CompletableFuture<String> generatePayslipCSV(Employee employee, 
                                                       SalaryDetails salaryDetails, 
                                                       String outputPath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String fileName = String.format("payslip_%d_%s.csv", 
                    employee.getEmpId(), 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM")));
                String fullPath = outputPath + File.separator + fileName;
                
                try (PrintWriter writer = new PrintWriter(new FileWriter(fullPath))) {
                    writer.println("Employee ID,Name,Department,Role,Month,Basic Salary,Allowances,Deductions,Tax,Net Salary");
                    writer.printf("%d,%s,%s,%s,%s,%.2f,%.2f,%.2f,%.2f,%.2f%n",
                        employee.getEmpId(),
                        employee.getName(),
                        employee.getDepartment(),
                        employee.getRole(),
                        LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        salaryDetails.getBasicSalary(),
                        salaryDetails.getAllowances(),
                        salaryDetails.getDeductions(),
                        salaryDetails.getTax(),
                        salaryDetails.getNetSalary()
                    );
                }
                
                logger.info("Payslip CSV generated successfully: {}", fullPath);
                return fullPath;
                
            } catch (IOException e) {
                logger.error("Error generating payslip CSV for employee: {}", employee.getName(), e);
                throw new RuntimeException("Failed to generate payslip CSV", e);
            }
        }, executorService);
    }

    /**
     * Generate payslips for multiple employees asynchronously
     * 
     * @param employees List of employees
     * @param outputPath Output directory path
     * @return CompletableFuture for batch processing
     */
    public CompletableFuture<List<String>> generateBatchPayslips(List<Employee> employees, 
                                                                 String outputPath) {
        List<CompletableFuture<String>> futures = employees.stream()
            .map(employee -> {
                SalaryDetails details = calculateNetSalary(employee);
                return generatePayslipTXT(employee, details, outputPath);
            })
            .toList();
        
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
            .thenApply(v -> futures.stream()
                .map(CompletableFuture::join)
                .toList());
    }

    /**
     * Shutdown the executor service
     */
    public void shutdown() {
        executorService.shutdown();
        logger.info("SalaryService executor service shutdown");
    }

    /**
     * Inner class to hold salary calculation details
     */
    public static class SalaryDetails {
        private final BigDecimal basicSalary;
        private final BigDecimal allowances;
        private final BigDecimal deductions;
        private final BigDecimal taxableIncome;
        private final BigDecimal tax;
        private final BigDecimal netSalary;

        public SalaryDetails(BigDecimal basicSalary, BigDecimal allowances, 
                           BigDecimal deductions, BigDecimal taxableIncome, 
                           BigDecimal tax, BigDecimal netSalary) {
            this.basicSalary = basicSalary;
            this.allowances = allowances;
            this.deductions = deductions;
            this.taxableIncome = taxableIncome;
            this.tax = tax;
            this.netSalary = netSalary;
        }

        // Getters
        public BigDecimal getBasicSalary() { return basicSalary; }
        public BigDecimal getAllowances() { return allowances; }
        public BigDecimal getDeductions() { return deductions; }
        public BigDecimal getTaxableIncome() { return taxableIncome; }
        public BigDecimal getTax() { return tax; }
        public BigDecimal getNetSalary() { return netSalary; }

        @Override
        public String toString() {
            return String.format("SalaryDetails{basic=%.2f, allowances=%.2f, deductions=%.2f, " +
                               "taxable=%.2f, tax=%.2f, net=%.2f}", 
                               basicSalary, allowances, deductions, taxableIncome, tax, netSalary);
        }
    }
}
