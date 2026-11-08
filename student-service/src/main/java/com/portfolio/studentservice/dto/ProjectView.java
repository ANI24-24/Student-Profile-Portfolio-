package com.portfolio.studentservice.dto;

/**
 * A project as returned by the Project Service (port 8083).
 * The Student Service never stores projects; it only reads them over HTTP.
 */
public record ProjectView(
        Long id,
        Long studentId,
        String title,
        String description,
        String techStack,
        String githubUrl,
        String status,
        boolean featured
) {
}
