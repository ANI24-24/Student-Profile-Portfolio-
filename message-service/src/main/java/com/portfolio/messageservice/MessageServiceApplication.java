package com.portfolio.messageservice;

import com.portfolio.messageservice.model.ContactMessage;
import com.portfolio.messageservice.service.MessageService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Message Service - stores contact-form messages sent to a student.
 * Runs as its own Spring Boot application on port 8084.
 */
@SpringBootApplication
public class MessageServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessageServiceApplication.class, args);
    }

    /**
     * Two sample messages in G. Anirudh's inbox (studentId 1).
     */
    @Bean
    CommandLineRunner loadMessages(MessageService messageService) {
        return args -> {
            messageService.send(new ContactMessage(1L,
                    "Kavya Raman",
                    "kavya.raman@example.com",
                    "Hackathon team",
                    "Saw your food quality project. We're building a team for the next campus hackathon "
                            + "and need someone who knows OpenCV. Interested?"));

            ContactMessage read = messageService.send(new ContactMessage(1L,
                    "Dr. S. Prakash",
                    "prakash@example.com",
                    "Unit 5 review",
                    "Please bring the microservices demo to Friday's lab. Run all services before class."));
            messageService.markRead(read.getId(), true);
    
        };
    }
}
