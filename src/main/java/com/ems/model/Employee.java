package com.ems.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Employee entity class representing an employee in the system.
 * Implements encapsulation with private fields and public getters/setters.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class Employee {
    private int empId;
    private String name;
    private String department;
    private String role;
    private BigDecimal salary;
    private String email;
    private String phone;
    private LocalDate dateJoined;

    /**
     * Default constructor
     */
    public Employee() {
    }

    /**
     * Parameterized constructor
     * 
     * @param empId Employee ID
     * @param name Employee name
     * @param department Department
     * @param role Role
     * @param salary Salary
     * @param email Email
     * @param phone Phone number
     * @param dateJoined Date joined
     */
    public Employee(int empId, String name, String department, String role, 
                   BigDecimal salary, String email, String phone, LocalDate dateJoined) {
        this.empId = empId;
        this.name = name;
        this.department = department;
        this.role = role;
        this.salary = salary;
        this.email = email;
        this.phone = phone;
        this.dateJoined = dateJoined;
    }

    /**
     * Constructor without empId (for new employees)
     * 
     * @param name Employee name
     * @param department Department
     * @param role Role
     * @param salary Salary
     * @param email Email
     * @param phone Phone number
     * @param dateJoined Date joined
     */
    public Employee(String name, String department, String role, 
                   BigDecimal salary, String email, String phone, LocalDate dateJoined) {
        this.name = name;
        this.department = department;
        this.role = role;
        this.salary = salary;
        this.email = email;
        this.phone = phone;
        this.dateJoined = dateJoined;
    }

    // Getters and Setters
    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDateJoined() {
        return dateJoined;
    }

    public void setDateJoined(LocalDate dateJoined) {
        this.dateJoined = dateJoined;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Employee employee = (Employee) obj;
        return empId == employee.empId && 
               Objects.equals(email, employee.email) && 
               Objects.equals(phone, employee.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(empId, email, phone);
    }

    @Override
    public String toString() {
        return "Employee{" +
                "empId=" + empId +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                ", role='" + role + '\'' +
                ", salary=" + salary +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", dateJoined=" + dateJoined +
                '}';
    }
}
