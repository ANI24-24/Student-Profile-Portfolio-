package com.portfolio.userservice.repository;

import com.portfolio.userservice.model.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {

    List<LoginAttempt> findTop10ByOrderByAttemptedAtDesc();

    List<LoginAttempt> findTop10ByEmailIgnoreCaseOrderByAttemptedAtDesc(String email);
}
