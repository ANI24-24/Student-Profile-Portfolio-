package com.portfolio.studentservice.client;

import com.portfolio.studentservice.dto.ProjectView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Service-to-service call: Student Service (8081) -> Project Service (8083).
 *
 * Every request carries the internal API key in the X-API-KEY header,
 * so the Project Service knows the caller is another microservice.
 */
@Component
public class ProjectServiceClient {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceClient.class);

    private final RestClient restClient;

    public ProjectServiceClient(RestClient.Builder builder,
                                @Value("${services.project.url}") String projectServiceUrl,
                                @Value("${services.project.api-key}") String internalApiKey) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = builder
                .baseUrl(projectServiceUrl)
                .requestFactory(requestFactory)
                .defaultHeader("X-API-KEY", internalApiKey)
                .build();
    }

    /** Projects of one student, or Optional.empty() if the Project Service cannot be reached. */
    public Optional<List<ProjectView>> findProjectsForStudent(Long studentId) {
        try {
            ProjectView[] projects = restClient.get()
                    .uri("/api/projects?studentId={id}", studentId)
                    .retrieve()
                    .body(ProjectView[].class);
            return Optional.of(projects == null ? List.of() : List.of(projects));
        } catch (RestClientException ex) {
            log.warn("Project Service unavailable while loading projects of student {}: {}",
                    studentId, ex.getMessage());
            return Optional.empty();
        }
    }

    /** Removes a deleted student's projects. Returns false if the Project Service could not be reached. */
    public boolean deleteProjectsForStudent(Long studentId) {
        try {
            restClient.delete()
                    .uri("/api/projects?studentId={id}", studentId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (RestClientException ex) {
            log.warn("Could not delete projects of student {}: {}", studentId, ex.getMessage());
            return false;
        }
    }
}
