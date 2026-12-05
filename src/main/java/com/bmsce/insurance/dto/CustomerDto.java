package com.bmsce.insurance.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class CustomerDto {

    private CustomerDto() {
    }

    public record CustomerResponse(
            Long customerId,
            Long userId,
            String username,
            String email,
            String fullName,
            String phone,
            String address,
            LocalDate dateOfBirth,
            String idProofNumber,
            String summaryLine,
            boolean active,
            LocalDateTime createdAt
    ) {
    }

    public static class CustomerUpdateRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^[+0-9() .-]{7,20}$", message = "Enter a valid phone number")
        private String phone;

        @NotBlank(message = "Address is required")
        private String address;

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        private String email;

        @Past(message = "Date of birth must be in the past")
        private LocalDate dateOfBirth;
        private String idProofNumber;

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

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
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
    }

    public static class AdminCreateCustomerRequest extends CustomerUpdateRequest {
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50, message = "Username must be 3 to 50 characters")
        private String username;

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Password must contain at least one letter and one number")
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
