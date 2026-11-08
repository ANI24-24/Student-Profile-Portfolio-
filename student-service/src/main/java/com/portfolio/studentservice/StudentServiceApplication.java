package com.portfolio.studentservice;

import com.portfolio.studentservice.model.Student;
import com.portfolio.studentservice.service.StudentService;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Student Service - owns student profiles (name, department, CGPA, skills, bio).
 * Runs as its own Spring Boot application on port 8081.
 */
@SpringBootApplication
public class StudentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }

    /**
     * Sample students, inserted at startup because H2 is in memory.
     * Insert order matters: the Project and Message services refer to
     * student 1 (G. Anirudh) and student 2 (Priya Sharma) by these ids.
     */
    @Bean
    CommandLineRunner loadStudents(StudentService studentService) {
        return args -> {
            studentService.createStudent(new Student(
                    "G. Anirudh",
                    "anirudh@example.com",
                    "Computer Science",
                    3,
                    8.7,
                    "Computer Science student at SRM Institute of Science and Technology, interested in "
                            + "web development, artificial intelligence and software development. "
                            + "I like building practical projects and trying new technologies.",
                    List.of("HTML", "CSS", "JavaScript", "React", "Java", "Spring Boot", "Python", "MySQL",
                            "Machine Learning")));

            studentService.createStudent(new Student(
                    "Priya Sharma",
                    "priya@example.com",
                    "Information Technology",
                    2,
                    7.9,
                    "",
                    List.of("Java", "Spring Boot")));

            studentService.createStudent(new Student(
                    "Arun Kumar",
                    "arun@example.com",
                    "Computer Science",
                    4,
                    6.8,
                    "Final-year student working on cloud deployments and DevOps pipelines.",
                    List.of("Docker", "AWS", "Linux", "Python")));

            studentService.createStudent(new Student(
                    "Meera Nair",
                    "meera@example.com",
                    "Electronics and Communication",
                    1,
                    9.1,
                    "First-year student who enjoys embedded systems and robotics clubs.",
                    List.of("C", "Arduino", "MATLAB")));
    
        };
    }
}
