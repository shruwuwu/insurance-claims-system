package com.bmsce.insurance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * Base class representing a person in the system.
 * Demonstrates Week 6 Java Concept: Inheritance & Method Overriding (base class).
 */
@MappedSuperclass
public abstract class Person {

    @Column(name = "full_name", nullable = false, length = 100)
    protected String fullName;

    @Column(name = "phone", nullable = false, length = 20)
    protected String phone;

    @Column(name = "address", nullable = false, length = 255)
    protected String address;

    public Person() {
    }

    public Person(String fullName, String phone, String address) {
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
    }

    /**
     * Polymorphic method overridden by Customer and Employee subclasses.
     */
    public String displayDetails() {
        return "Name: " + fullName + ", Phone: " + phone + ", Address: " + address;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
