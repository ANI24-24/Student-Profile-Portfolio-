package com.portfolio.projectservice;

import com.portfolio.projectservice.model.Project;
import com.portfolio.projectservice.model.ProjectStatus;
import com.portfolio.projectservice.service.ProjectService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Project Service - owns the projects shown in each student's portfolio.
 * Runs as its own Spring Boot application on port 8083.
 */
@SpringBootApplication
public class ProjectServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjectServiceApplication.class, args);
    }

    /**
     * Sample projects. studentId 1 = G. Anirudh, 2 = Priya Sharma, 3 = Arun Kumar
     * (the ids the Student Service gives its sample students).
     */
    @Bean
    CommandLineRunner loadProjects(ProjectService projectService) {
        return args -> {
            Project microservices = projectService.addProject(new Project(1L,
                    "Student Portfolio Microservices",
                    "This portfolio, split into four Spring Boot services on ports 8081 to 8084, "
                            + "secured with API keys and served to a React frontend.",
                    "Java, Spring Boot, React, H2, MySQL",
                    "https://github.com/ANI24-24",
                    ProjectStatus.COMPLETED));

            Project foodQuality = projectService.addProject(new Project(1L,
                    "AI Food Quality System",
                    "Detects food quality from photos using image processing and machine learning.",
                    "Python, OpenCV, TensorFlow",
                    "https://github.com/ANI24-24",
                    ProjectStatus.COMPLETED));

            projectService.addProject(new Project(1L,
                    "Credit Card Fraud Detection",
                    "A machine learning model that flags transactions likely to be fraudulent.",
                    "Python, scikit-learn, Pandas",
                    "https://github.com/ANI24-24",
                    ProjectStatus.IN_PROGRESS));

            projectService.addProject(new Project(1L,
                    "Library Management System",
                    "Manages books, student members and issue/return transactions for a college library.",
                    "Java, MySQL",
                    "https://github.com/ANI24-24",
                    ProjectStatus.PLANNED));

            projectService.setFeatured(microservices.getId(), true);
            projectService.setFeatured(foodQuality.getId(), true);

            projectService.addProject(new Project(2L,
                    "Spring Boot Library API",
                    "REST API for borrowing and returning books.",
                    "Java, Spring Boot",
                    "",
                    ProjectStatus.IN_PROGRESS));

            Project pipeline = projectService.addProject(new Project(3L,
                    "CI/CD Pipeline for Campus Apps",
                    "Builds, tests and deploys student web apps on every push.",
                    "GitHub Actions, Docker, AWS",
                    "",
                    ProjectStatus.COMPLETED));
            projectService.setFeatured(pipeline.getId(), true);
    
        };
    }
}
