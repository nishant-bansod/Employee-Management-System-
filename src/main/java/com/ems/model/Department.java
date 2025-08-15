package com.ems.model;

import java.util.Objects;

/**
 * Department entity class representing a department in the organization.
 * 
 * @author EMS Team
 * @version 1.0
 */
public class Department {
    private int deptId;
    private String name;
    private String description;
    private String manager;

    /**
     * Default constructor
     */
    public Department() {
    }

    /**
     * Parameterized constructor
     * 
     * @param deptId Department ID
     * @param name Department name
     * @param description Department description
     * @param manager Department manager
     */
    public Department(int deptId, String name, String description, String manager) {
        this.deptId = deptId;
        this.name = name;
        this.description = description;
        this.manager = manager;
    }

    /**
     * Constructor without deptId (for new departments)
     * 
     * @param name Department name
     * @param description Department description
     * @param manager Department manager
     */
    public Department(String name, String description, String manager) {
        this.name = name;
        this.description = description;
        this.manager = manager;
    }

    // Getters and Setters
    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Department that = (Department) obj;
        return deptId == that.deptId && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deptId, name);
    }

    @Override
    public String toString() {
        return "Department{" +
                "deptId=" + deptId +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", manager='" + manager + '\'' +
                '}';
    }
}
