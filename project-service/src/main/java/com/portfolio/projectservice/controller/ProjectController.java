package com.portfolio.projectservice.controller;

import com.portfolio.projectservice.config.ApiKeyInterceptor;
import com.portfolio.projectservice.exception.ApiException;
import com.portfolio.projectservice.model.Project;
import com.portfolio.projectservice.model.ProjectStatus;
import com.portfolio.projectservice.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST API of the Project Service - http://localhost:8083/api/projects
 * Every request needs the X-API-KEY header.
 */
// Lets the React app on port 5173 call this controller (WebConfig adds the same rule
// for the 401 answers that ApiKeyInterceptor sends before a controller is reached).
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private static final String INTERNAL_CLIENT = "internal-services";

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET /api/projects   ?studentId=1   &status=COMPLETED
    @GetMapping
    public List<Project> getProjects(@RequestParam(required = false) Long studentId,
                                     @RequestParam(required = false) ProjectStatus status) {
        return projectService.getProjects(studentId, status);
    }

    // GET /api/projects/1
    @GetMapping("/{id}")
    public Project getProject(@PathVariable Long id) {
        return projectService.getProject(id);
    }

    // POST /api/projects   body: { studentId, title, description, techStack, githubUrl, status }
    @PostMapping
    public ResponseEntity<Project> addProject(@Valid @RequestBody Project project) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addProject(project));
    }

    // PUT /api/projects/1/status?value=COMPLETED
    @PutMapping("/{id}/status")
    public Project updateStatus(@PathVariable Long id, @RequestParam("value") ProjectStatus status) {
        return projectService.updateStatus(id, status);
    }

    // PUT /api/projects/1/feature?value=true
    @PutMapping("/{id}/feature")
    public Project setFeatured(@PathVariable Long id,
                               @RequestParam(value = "value", defaultValue = "true") boolean featured) {
        return projectService.setFeatured(id, featured);
    }

    // DELETE /api/projects/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * DELETE /api/projects?studentId=1
     * Called by the Student Service when a student is deleted. Only the
     * internal API key may use it; the web-frontend key gets 403 Forbidden.
     */
    @DeleteMapping
    public Map<String, Object> deleteProjectsForStudent(
            @RequestParam Long studentId,
            @RequestAttribute(ApiKeyInterceptor.CLIENT_ATTRIBUTE) String apiClient) {
        if (!INTERNAL_CLIENT.equals(apiClient)) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Only other microservices (internal API key) can bulk-delete projects.");
        }
        long removed = projectService.deleteProjectsForStudent(studentId);
        return Map.of("studentId", studentId, "removed", removed);
    }
}
