package com.bmsce.insurance.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Customer entity representing a registered insurance customer.
 * Demonstrates Week 2 (Classes & Objects), Week 3 (Constructors, 'this', methods),
 * and Week 6 (Inheritance from Person & Overriding displayDetails()).
 */
@Entity
@Table(name = "customers")
public class Customer extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long customerId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "id_proof_number", length = 50)
    private String idProofNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Customer() {
        super();
    }

    public Customer(User user, String fullName, String phone, String address,
                    LocalDate dateOfBirth, String idProofNumber) {
        super(fullName, phone, address);
        this.user = user;
        this.dateOfBirth = dateOfBirth;
        this.idProofNumber = idProofNumber;
        this.createdAt = LocalDateTime.now();
    }

    public void updateContactDetails(String fullName, String phone, String address) {
        this.fullName = fullName;
        this.phone = phone;
        this.address = address;
    }

    @Override
    public String displayDetails() {
        return "Customer #" + customerId + " - " + fullName
                + " | Phone: " + phone + " | Address: " + address;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getIdProofNumber() {
        return idProofNumber;
    }

    public void setIdProofNumber(String idProofNumber) {
        this.idProofNumber = idProofNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
