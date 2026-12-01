package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserUserId(Long userId);
    Optional<Customer> findByUserUsername(String username);

    @Query("SELECT c FROM Customer c JOIN FETCH c.user ORDER BY c.customerId ASC")
    List<Customer> findAllWithUser();
}
