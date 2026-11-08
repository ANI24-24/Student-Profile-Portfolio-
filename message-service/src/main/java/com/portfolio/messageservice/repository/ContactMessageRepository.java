package com.portfolio.messageservice.repository;

import com.portfolio.messageservice.model.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {

    List<ContactMessage> findByStudentIdOrderByReceivedAtDesc(Long studentId);

    long countByStudentId(Long studentId);

    long countByStudentIdAndReadFalse(Long studentId);

    long countBySenderEmailIgnoreCaseAndReceivedAtAfter(String senderEmail, Instant after);
}
