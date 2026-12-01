package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.DomainEnums.PaymentStatus;
import com.bmsce.insurance.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT p FROM Payment p JOIN FETCH p.policy pol JOIN FETCH pol.product JOIN FETCH p.customer c JOIN FETCH c.user ORDER BY p.transactionDate DESC")
    List<Payment> findAllWithDetails();

    @Query("SELECT p FROM Payment p JOIN FETCH p.policy pol JOIN FETCH pol.product JOIN FETCH p.customer c JOIN FETCH c.user WHERE c.customerId = :customerId ORDER BY p.transactionDate DESC")
    List<Payment> findByCustomerIdWithDetails(@Param("customerId") Long customerId);

    @Query("SELECT p FROM Payment p JOIN FETCH p.policy pol JOIN FETCH pol.product JOIN FETCH p.customer c JOIN FETCH c.user WHERE p.paymentId = :paymentId")
    Optional<Payment> findByIdWithDetails(@Param("paymentId") Long paymentId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentStatus = :status")
    BigDecimal sumAmountByStatus(@Param("status") PaymentStatus status);

    long countByPaymentStatus(PaymentStatus status);
}
