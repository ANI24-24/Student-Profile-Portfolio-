package com.portfolio.messageservice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * A message sent through the portfolio's contact form.
 * studentId says whose inbox it belongs to (a student in the Student Service).
 */
@Entity
@Table(name = "contact_messages")
public class ContactMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotNull(message = "studentId is required")
    private Long studentId;

    @NotBlank(message = "Your name is required")
    @Size(max = 80, message = "Name can be at most 80 characters")
    private String senderName;

    @NotBlank(message = "Your email is required")
    @Email(message = "Email must be valid")
    private String senderEmail;

    @Size(max = 120, message = "Subject can be at most 120 characters")
    private String subject;

    @NotBlank(message = "Message is required")
    @Size(max = 2000, message = "Message can be at most 2000 characters")
    @Column(length = 2000)
    private String body;

    @Column(name = "is_read")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean read;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Instant receivedAt;

    protected ContactMessage() {
    }

    public ContactMessage(Long studentId, String senderName, String senderEmail, String subject, String body) {
        this.studentId = studentId;
        this.senderName = senderName;
        this.senderEmail = senderEmail;
        this.subject = subject;
        this.body = body;
    }

    @PrePersist
    void onCreate() {
        receivedAt = Instant.now();
    }

    public Long getId() { return id; }

    public Long getStudentId() { return studentId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderEmail() { return senderEmail; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public Instant getReceivedAt() { return receivedAt; }
}
