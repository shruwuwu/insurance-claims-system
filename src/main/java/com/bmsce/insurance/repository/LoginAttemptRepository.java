package com.bmsce.insurance.repository;

import com.bmsce.insurance.entity.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
    List<LoginAttempt> findTop50ByOrderByAttemptedAtDesc();
    long countBySuccessTrue();
    long countBySuccessFalse();
}
