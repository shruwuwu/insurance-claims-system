package com.bmsce.insurance.controller;

import com.bmsce.insurance.dto.PaymentDto.*;
import com.bmsce.insurance.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> listPayments(Authentication authentication) {
        return ResponseEntity.ok(paymentService.getPaymentsForUser(authentication.getName(), isAdmin(authentication)));
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> payPremium(@Valid @RequestBody PaymentRequest request,
                                                      Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.processPayment(authentication.getName(), request, isAdmin(authentication)));
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<PaymentReceipt> getReceipt(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(paymentService.getReceipt(id, authentication.getName(), isAdmin(authentication)));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
