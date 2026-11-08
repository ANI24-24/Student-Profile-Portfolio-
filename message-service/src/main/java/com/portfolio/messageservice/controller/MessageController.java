package com.portfolio.messageservice.controller;

import com.portfolio.messageservice.model.ContactMessage;
import com.portfolio.messageservice.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST API of the Message Service - http://localhost:8084/api/messages
 */
// Lets the React app on port 5173 call this controller (WebConfig adds the same rule
// for the 401 answers that ApiKeyInterceptor sends before a controller is reached).
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // POST /api/messages   body: { studentId, senderName, senderEmail, subject, body }
    @PostMapping
    public ResponseEntity<ContactMessage> send(@Valid @RequestBody ContactMessage message) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messageService.send(message));
    }

    // GET /api/messages?studentId=1
    @GetMapping
    public List<ContactMessage> inbox(@RequestParam Long studentId) {
        return messageService.inbox(studentId);
    }

    // GET /api/messages/stats?studentId=1
    @GetMapping("/stats")
    public Map<String, Object> stats(@RequestParam Long studentId) {
        return messageService.stats(studentId);
    }

    // PUT /api/messages/1/read?value=true
    @PutMapping("/{id}/read")
    public ContactMessage markRead(@PathVariable Long id,
                                   @RequestParam(value = "value", defaultValue = "true") boolean read) {
        return messageService.markRead(id, read);
    }

    // DELETE /api/messages/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        messageService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
