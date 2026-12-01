package com.bmsce.insurance.entity;

/**
 * Represents an insurance staff/administrator profile.
 * Demonstrates Week 6 Java Concept: Inheritance (extends Person) and Method Overriding.
 */
public class Employee extends Person {

    private String employeeCode;
    private String department;
    private String designation;

    public Employee() {
        super();
    }

    public Employee(String fullName, String phone, String address,
                    String employeeCode, String department, String designation) {
        super(fullName, phone, address);
        this.employeeCode = employeeCode;
        this.department = department;
        this.designation = designation;
    }

    @Override
    public String displayDetails() {
        return "Employee [" + employeeCode + "] " + fullName
                + " | " + designation + " (" + department + ") | Phone: " + phone;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }
}
