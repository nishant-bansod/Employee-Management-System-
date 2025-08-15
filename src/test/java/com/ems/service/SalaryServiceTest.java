package com.ems.service;

import com.ems.model.Employee;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for SalaryService
 * Tests salary calculations and payslip generation
 * 
 * @author EMS Team
 * @version 1.0
 */
class SalaryServiceTest {
    
    private SalaryService salaryService;
    private Employee testEmployee;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() {
        salaryService = new SalaryService();
        
        testEmployee = new Employee(
            1,
            "John Doe",
            "IT",
            "Developer",
            new BigDecimal("50000.00"),
            "john.doe@company.com",
            "1234567890",
            LocalDate.of(2023, 1, 15)
        );
    }
    
    @AfterEach
    void tearDown() {
        if (salaryService != null) {
            salaryService.shutdown();
        }
    }

    @Test
    @DisplayName("Test salary calculation for low income")
    void testSalaryCalculationLowIncome() {
        Employee lowIncomeEmployee = new Employee(
            2,
            "Low Income",
            "HR",
            "Assistant",
            new BigDecimal("30000.00"),
            "low@company.com",
            "1111111111",
            LocalDate.of(2023, 1, 15)
        );
        
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(lowIncomeEmployee);
        
        // Basic salary: 30000
        // Allowances: 30000 * 0.15 = 4500
        // Deductions: 30000 * 0.05 = 1500
        // Taxable income: 30000 + 4500 - 1500 = 33000
        // Tax: 0 (below 50000 threshold)
        // Net salary: 33000
        
        assertEquals(new BigDecimal("30000.00"), details.getBasicSalary());
        assertEquals(new BigDecimal("4500.00"), details.getAllowances());
        assertEquals(new BigDecimal("1500.00"), details.getDeductions());
        assertEquals(new BigDecimal("33000.00"), details.getTaxableIncome());
        assertEquals(BigDecimal.ZERO, details.getTax());
        assertEquals(new BigDecimal("33000.00"), details.getNetSalary());
    }

    @Test
    @DisplayName("Test salary calculation for medium income")
    void testSalaryCalculationMediumIncome() {
        Employee mediumIncomeEmployee = new Employee(
            3,
            "Medium Income",
            "IT",
            "Developer",
            new BigDecimal("70000.00"),
            "medium@company.com",
            "2222222222",
            LocalDate.of(2023, 1, 15)
        );
        
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(mediumIncomeEmployee);
        
        // Basic salary: 70000
        // Allowances: 70000 * 0.15 = 10500
        // Deductions: 70000 * 0.05 = 3500
        // Taxable income: 70000 + 10500 - 3500 = 77000
        // Tax: (77000 - 50000) * 0.10 = 2700
        // Net salary: 77000 - 2700 = 74300
        
        assertEquals(new BigDecimal("70000.00"), details.getBasicSalary());
        assertEquals(new BigDecimal("10500.00"), details.getAllowances());
        assertEquals(new BigDecimal("3500.00"), details.getDeductions());
        assertEquals(new BigDecimal("77000.00"), details.getTaxableIncome());
        assertEquals(new BigDecimal("2700.00"), details.getTax());
        assertEquals(new BigDecimal("74300.00"), details.getNetSalary());
    }

    @Test
    @DisplayName("Test salary calculation for high income")
    void testSalaryCalculationHighIncome() {
        Employee highIncomeEmployee = new Employee(
            4,
            "High Income",
            "Management",
            "Director",
            new BigDecimal("150000.00"),
            "high@company.com",
            "3333333333",
            LocalDate.of(2023, 1, 15)
        );
        
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(highIncomeEmployee);
        
        // Basic salary: 150000
        // Allowances: 150000 * 0.15 = 22500
        // Deductions: 150000 * 0.05 = 7500
        // Taxable income: 150000 + 22500 - 7500 = 165000
        // Tax calculation:
        //   - First 50000: 0 tax
        //   - Next 50000: 50000 * 0.10 = 5000
        //   - Remaining 65000: 65000 * 0.20 = 13000
        //   - Total tax: 5000 + 13000 = 18000
        // Net salary: 165000 - 18000 = 147000
        
        assertEquals(new BigDecimal("150000.00"), details.getBasicSalary());
        assertEquals(new BigDecimal("22500.00"), details.getAllowances());
        assertEquals(new BigDecimal("7500.00"), details.getDeductions());
        assertEquals(new BigDecimal("165000.00"), details.getTaxableIncome());
        assertEquals(new BigDecimal("18000.00"), details.getTax());
        assertEquals(new BigDecimal("147000.00"), details.getNetSalary());
    }

    @Test
    @DisplayName("Test salary calculation with zero salary")
    void testSalaryCalculationZeroSalary() {
        Employee zeroSalaryEmployee = new Employee(
            5,
            "Zero Salary",
            "Intern",
            "Intern",
            BigDecimal.ZERO,
            "zero@company.com",
            "4444444444",
            LocalDate.of(2023, 1, 15)
        );
        
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(zeroSalaryEmployee);
        
        assertEquals(BigDecimal.ZERO, details.getBasicSalary());
        assertEquals(BigDecimal.ZERO, details.getAllowances());
        assertEquals(BigDecimal.ZERO, details.getDeductions());
        assertEquals(BigDecimal.ZERO, details.getTaxableIncome());
        assertEquals(BigDecimal.ZERO, details.getTax());
        assertEquals(BigDecimal.ZERO, details.getNetSalary());
    }

    @Test
    @DisplayName("Test generate payslip TXT")
    void testGeneratePayslipTXT() throws Exception {
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(testEmployee);
        
        CompletableFuture<String> future = salaryService.generatePayslipTXT(
            testEmployee, details, tempDir.toString());
        
        String filePath = future.get();
        
        assertNotNull(filePath, "File path should not be null");
        assertTrue(new File(filePath).exists(), "Payslip file should be created");
        assertTrue(filePath.endsWith(".txt"), "File should have .txt extension");
        
        // Verify file content
        File file = new File(filePath);
        assertTrue(file.length() > 0, "File should not be empty");
    }

    @Test
    @DisplayName("Test generate payslip CSV")
    void testGeneratePayslipCSV() throws Exception {
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(testEmployee);
        
        CompletableFuture<String> future = salaryService.generatePayslipCSV(
            testEmployee, details, tempDir.toString());
        
        String filePath = future.get();
        
        assertNotNull(filePath, "File path should not be null");
        assertTrue(new File(filePath).exists(), "Payslip file should be created");
        assertTrue(filePath.endsWith(".csv"), "File should have .csv extension");
        
        // Verify file content
        File file = new File(filePath);
        assertTrue(file.length() > 0, "File should not be empty");
    }

    @Test
    @DisplayName("Test generate batch payslips")
    void testGenerateBatchPayslips() throws Exception {
        Employee employee1 = new Employee(
            1,
            "Employee 1",
            "IT",
            "Developer",
            new BigDecimal("50000.00"),
            "emp1@company.com",
            "1111111111",
            LocalDate.of(2023, 1, 15)
        );
        
        Employee employee2 = new Employee(
            2,
            "Employee 2",
            "HR",
            "Manager",
            new BigDecimal("60000.00"),
            "emp2@company.com",
            "2222222222",
            LocalDate.of(2023, 2, 20)
        );
        
        List<Employee> employees = List.of(employee1, employee2);
        
        CompletableFuture<List<String>> future = salaryService.generateBatchPayslips(
            employees, tempDir.toString());
        
        List<String> filePaths = future.get();
        
        assertNotNull(filePaths, "File paths should not be null");
        assertEquals(2, filePaths.size(), "Should generate 2 payslip files");
        
        // Verify all files exist
        for (String filePath : filePaths) {
            assertTrue(new File(filePath).exists(), "Payslip file should be created: " + filePath);
            assertTrue(filePath.endsWith(".txt"), "File should have .txt extension: " + filePath);
        }
    }

    @Test
    @DisplayName("Test generate payslip with null employee")
    void testGeneratePayslipWithNullEmployee() {
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(testEmployee);
        
        assertThrows(NullPointerException.class, () -> {
            salaryService.generatePayslipTXT(null, details, tempDir.toString());
        }, "Should throw NullPointerException for null employee");
    }

    @Test
    @DisplayName("Test generate payslip with null details")
    void testGeneratePayslipWithNullDetails() {
        assertThrows(NullPointerException.class, () -> {
            salaryService.generatePayslipTXT(testEmployee, null, tempDir.toString());
        }, "Should throw NullPointerException for null details");
    }

    @Test
    @DisplayName("Test generate payslip with invalid directory")
    void testGeneratePayslipWithInvalidDirectory() {
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(testEmployee);
        
        assertThrows(RuntimeException.class, () -> {
            salaryService.generatePayslipTXT(testEmployee, details, "/invalid/path/that/does/not/exist").get();
        }, "Should throw RuntimeException for invalid directory");
    }

    @Test
    @DisplayName("Test SalaryDetails toString method")
    void testSalaryDetailsToString() {
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(testEmployee);
        
        String toString = details.toString();
        
        assertNotNull(toString, "toString should not be null");
        assertTrue(toString.contains("SalaryDetails"), "Should contain class name");
        assertTrue(toString.contains("basic="), "Should contain basic salary");
        assertTrue(toString.contains("allowances="), "Should contain allowances");
        assertTrue(toString.contains("deductions="), "Should contain deductions");
        assertTrue(toString.contains("taxable="), "Should contain taxable income");
        assertTrue(toString.contains("tax="), "Should contain tax");
        assertTrue(toString.contains("net="), "Should contain net salary");
    }

    @Test
    @DisplayName("Test SalaryDetails getters")
    void testSalaryDetailsGetters() {
        SalaryService.SalaryDetails details = salaryService.calculateNetSalary(testEmployee);
        
        assertNotNull(details.getBasicSalary(), "Basic salary should not be null");
        assertNotNull(details.getAllowances(), "Allowances should not be null");
        assertNotNull(details.getDeductions(), "Deductions should not be null");
        assertNotNull(details.getTaxableIncome(), "Taxable income should not be null");
        assertNotNull(details.getTax(), "Tax should not be null");
        assertNotNull(details.getNetSalary(), "Net salary should not be null");
        
        assertTrue(details.getBasicSalary().compareTo(BigDecimal.ZERO) >= 0, "Basic salary should be non-negative");
        assertTrue(details.getAllowances().compareTo(BigDecimal.ZERO) >= 0, "Allowances should be non-negative");
        assertTrue(details.getDeductions().compareTo(BigDecimal.ZERO) >= 0, "Deductions should be non-negative");
        assertTrue(details.getTaxableIncome().compareTo(BigDecimal.ZERO) >= 0, "Taxable income should be non-negative");
        assertTrue(details.getTax().compareTo(BigDecimal.ZERO) >= 0, "Tax should be non-negative");
        assertTrue(details.getNetSalary().compareTo(BigDecimal.ZERO) >= 0, "Net salary should be non-negative");
    }
}
