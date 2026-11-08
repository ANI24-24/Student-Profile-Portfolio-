package com.portfolio.projectservice.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * A project in a student's portfolio. Stored in this service's own database (projectdb).
 *
 * studentId is a plain Long, not a JPA relationship: the Student entity lives in a
 * different service and a different database (same idea as Attempt.userId in the
 * Multiplication example).
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotNull(message = "studentId is required")
    private Long studentId;

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title can be at most 100 characters")
    private String title;

    @Column(length = 1000)
    @Size(max = 1000, message = "Description can be at most 1000 characters")
    private String description;

    private String techStack;

    private String githubUrl;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY) // set only through PUT /feature
    private boolean featured;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Instant createdAt;

    protected Project() {
    }

    public Project(Long studentId, String title, String description, String techStack,
                   String githubUrl, ProjectStatus status) {
        this.studentId = studentId;
        this.title = title;
        this.description = description;
        this.techStack = techStack;
        this.githubUrl = githubUrl;
        this.status = status;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() { return id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTechStack() { return techStack; }
    public void setTechStack(String techStack) { this.techStack = techStack; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public Instant getCreatedAt() { return createdAt; }
}
