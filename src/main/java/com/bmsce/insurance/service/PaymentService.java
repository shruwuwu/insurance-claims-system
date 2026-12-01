package com.bmsce.insurance.service;

import com.bmsce.insurance.dto.PaymentDto;
import java.util.List;

/**
 * Payment service interface defining core premium payment operations.
 * Demonstrates Week 9 Java Concept: Interfaces.
 */
public interface PaymentService {

    PaymentDto.PaymentResponse processPayment(String username, PaymentDto.PaymentRequest request, boolean isAdmin);

    PaymentDto.PaymentReceipt getReceipt(Long paymentId, String username, boolean isAdmin);

    List<PaymentDto.PaymentResponse> getPaymentsForUser(String username, boolean isAdmin);
}
