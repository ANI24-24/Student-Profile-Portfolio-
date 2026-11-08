package com.portfolio.studentservice.dto;

import java.util.List;

/**
 * GET /api/students/{id}/portfolio
 *
 * Built from two services: the profile comes from this service's database,
 * the project figures come from the Project Service. If the Project Service is
 * down, projectServiceAvailable is false and the project figures are empty.
 */
public record PortfolioSummary(
        Long studentId,
        String name,
        String email,
        String department,
        Integer yearOfStudy,
        Double cgpa,
        String academicStanding,
        String bio,
        List<String> skills,
        int totalProjects,
        long completedProjects,
        List<ProjectView> featuredProjects,
        int profileCompleteness,
        boolean projectServiceAvailable
) {
}
