package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.CustomerDto.*;
import com.bmsce.insurance.entity.Customer;
import com.bmsce.insurance.entity.DomainEnums.Role;
import com.bmsce.insurance.entity.DomainEnums.Severity;
import com.bmsce.insurance.entity.User;
import com.bmsce.insurance.repository.CustomerRepository;
import com.bmsce.insurance.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityAuditService securityAuditService;

    public CustomerService(CustomerRepository customerRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           SecurityAuditService securityAuditService) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityAuditService = securityAuditService;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAllWithUser().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Customer profile not found for user: " + username));
        return toDto(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long customerId, String actorUsername, boolean isAdmin) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        if (!isAdmin && !customer.getUser().getUsername().equals(actorUsername)) {
            securityAuditService.recordSecurityEvent(
                    "UNAUTHORIZED_ACCESS", Severity.HIGH, actorUsername, "127.0.0.1",
                    "/api/customers/" + customerId,
                    "Customer '" + actorUsername + "' attempted to access profile of customer #" + customerId
            );
            throw new SecurityException("You can only view your own customer profile.");
        }
        return toDto(customer);
    }

    @Transactional
    public CustomerResponse updateMyProfile(String username, CustomerUpdateRequest req) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Customer profile not found."));
        User user = customer.getUser();

        String newEmail = req.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmail(newEmail)) {
            throw new IllegalArgumentException("Email is already in use by another account.");
        }

        user.setEmail(newEmail);
        userRepository.save(user);

        // Week 3 method call on Customer object
        customer.updateContactDetails(req.getFullName().trim(), req.getPhone().trim(), req.getAddress().trim());
        customer.setDateOfBirth(req.getDateOfBirth());
        customer.setIdProofNumber(req.getIdProofNumber());
        Customer saved = customerRepository.save(customer);

        securityAuditService.recordAudit(
                "CUSTOMER", saved.getCustomerId(), "PROFILE_UPDATED", username,
                null, saved.getFullName(), "Updated customer contact details"
        );
        return toDto(saved);
    }

    @Transactional
    public CustomerResponse createCustomerByAdmin(AdminCreateCustomerRequest req, String adminUsername) {
        String username = req.getUsername().trim();
        String email = req.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User user = new User(username, email, passwordEncoder.encode(req.getPassword()), Role.CUSTOMER);
        user = userRepository.save(user);

        Customer customer = new Customer(
                user,
                req.getFullName().trim(),
                req.getPhone().trim(),
                req.getAddress().trim(),
                req.getDateOfBirth(),
                req.getIdProofNumber()
        );
        customer = customerRepository.save(customer);

        securityAuditService.recordAudit(
                "CUSTOMER", customer.getCustomerId(), "ADMIN_CREATED", adminUsername,
                null, username, "Admin created customer account: " + customer.getFullName()
        );
        return toDto(customer);
    }

    @Transactional
    public CustomerResponse updateCustomerByAdmin(Long customerId, CustomerUpdateRequest req, String adminUsername) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        User user = customer.getUser();
        String newEmail = req.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmail(newEmail)) {
            throw new IllegalArgumentException("Email is already in use by another account.");
        }
        user.setEmail(newEmail);
        userRepository.save(user);
        customer.updateContactDetails(req.getFullName().trim(), req.getPhone().trim(), req.getAddress().trim());
        customer.setDateOfBirth(req.getDateOfBirth());
        customer.setIdProofNumber(req.getIdProofNumber());
        Customer saved = customerRepository.save(customer);
        securityAuditService.recordAudit("CUSTOMER", customerId, "ADMIN_UPDATED", adminUsername,
                null, saved.getFullName(), "Admin updated customer details");
        return toDto(saved);
    }

    @Transactional
    public CustomerResponse deactivateCustomer(Long customerId, String adminUsername) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        customer.getUser().setEnabled(false);
        userRepository.save(customer.getUser());
        securityAuditService.recordAudit("CUSTOMER", customerId, "DEACTIVATED", adminUsername,
                "ACTIVE", "INACTIVE", "Admin deactivated customer account");
        return toDto(customer);
    }

    @Transactional
    public CustomerResponse activateCustomer(Long customerId, String adminUsername) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        customer.getUser().setEnabled(true);
        userRepository.save(customer.getUser());
        securityAuditService.recordAudit("CUSTOMER", customerId, "ACTIVATED", adminUsername,
                "INACTIVE", "ACTIVE", "Admin reactivated customer account");
        return toDto(customer);
    }

    public CustomerResponse toDto(Customer c) {
        return new CustomerResponse(
                c.getCustomerId(),
                c.getUser().getUserId(),
                c.getUser().getUsername(),
                c.getUser().getEmail(),
                c.getFullName(),
                c.getPhone(),
                c.getAddress(),
                c.getDateOfBirth(),
                c.getIdProofNumber(),
                c.displayDetails(),
                c.getUser().isEnabled(),
                c.getCreatedAt()
        );
    }
}
