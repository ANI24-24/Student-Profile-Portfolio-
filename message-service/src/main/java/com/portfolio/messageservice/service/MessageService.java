package com.portfolio.messageservice.service;

import com.portfolio.messageservice.exception.ApiException;
import com.portfolio.messageservice.exception.ResourceNotFoundException;
import com.portfolio.messageservice.model.ContactMessage;
import com.portfolio.messageservice.repository.ContactMessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business layer for contact messages.
 *
 *  BR7 - One email address can send at most 3 messages in 10 minutes (stops form spam).
 */
@Service
public class MessageService {

    static final int MAX_MESSAGES_PER_WINDOW = 3;
    static final Duration WINDOW = Duration.ofMinutes(10);

    private final ContactMessageRepository repository;

    public MessageService(ContactMessageRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ContactMessage send(ContactMessage message) {
        String email = message.getSenderEmail().trim().toLowerCase();

        // BR7
        long recent = repository.countBySenderEmailIgnoreCaseAndReceivedAtAfter(email, Instant.now().minus(WINDOW));
        if (recent >= MAX_MESSAGES_PER_WINDOW) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "You've sent " + MAX_MESSAGES_PER_WINDOW + " messages in the last 10 minutes. "
                            + "Wait a few minutes and send again.");
        }

        message.setSenderEmail(email);
        message.setSenderName(message.getSenderName().trim());
        message.setRead(false);
        return repository.save(message);
    }

    public List<ContactMessage> inbox(Long studentId) {
        return repository.findByStudentIdOrderByReceivedAtDesc(studentId);
    }

    public Map<String, Object> stats(Long studentId) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("studentId", studentId);
        stats.put("total", repository.countByStudentId(studentId));
        stats.put("unread", repository.countByStudentIdAndReadFalse(studentId));
        return stats;
    }

    @Transactional
    public ContactMessage markRead(Long id, boolean read) {
        ContactMessage message = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found with id " + id));
        message.setRead(read);
        return repository.save(message);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Message not found with id " + id);
        }
        repository.deleteById(id);
    }
}
