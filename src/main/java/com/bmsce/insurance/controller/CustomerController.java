package com.bmsce.insurance.controller;

import com.bmsce.insurance.dto.CustomerDto.*;
import com.bmsce.insurance.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> listAll() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createByAdmin(@Valid @RequestBody AdminCreateCustomerRequest req,
                                                          Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createCustomerByAdmin(req, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> updateByAdmin(@PathVariable Long id,
                                                          @Valid @RequestBody CustomerUpdateRequest req,
                                                          Authentication authentication) {
        return ResponseEntity.ok(customerService.updateCustomerByAdmin(id, req, authentication.getName()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> deactivateByAdmin(@PathVariable Long id,
                                                               Authentication authentication) {
        return ResponseEntity.ok(customerService.deactivateCustomer(id, authentication.getName()));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CustomerResponse> activateByAdmin(@PathVariable Long id,
                                                            Authentication authentication) {
        return ResponseEntity.ok(customerService.activateCustomer(id, authentication.getName()));
    }

    @GetMapping("/me")
    public ResponseEntity<CustomerResponse> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(customerService.getMyProfile(authentication.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<CustomerResponse> updateMyProfile(@Valid @RequestBody CustomerUpdateRequest req,
                                                            Authentication authentication) {
        return ResponseEntity.ok(customerService.updateMyProfile(authentication.getName(), req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getById(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return ResponseEntity.ok(customerService.getCustomerById(id, authentication.getName(), isAdmin));
    }
}
