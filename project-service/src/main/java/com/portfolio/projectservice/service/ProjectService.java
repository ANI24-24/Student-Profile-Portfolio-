package com.portfolio.projectservice.service;

import com.portfolio.projectservice.exception.BusinessRuleException;
import com.portfolio.projectservice.exception.ResourceNotFoundException;
import com.portfolio.projectservice.model.Project;
import com.portfolio.projectservice.model.ProjectStatus;
import com.portfolio.projectservice.repository.ProjectRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business layer for portfolio projects.
 *
 *  BR3 - At most 5 projects per student, and no two projects with the same title.
 *  BR4 - Only COMPLETED projects can be featured; a project that leaves
 *        COMPLETED loses its featured flag.
 */
@Service
public class ProjectService {

    static final int MAX_PROJECTS_PER_STUDENT = 5;

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<Project> getProjects(Long studentId, ProjectStatus status) {
        if (studentId != null && status != null) {
            return projectRepository.findByStudentIdAndStatusOrderByIdAsc(studentId, status);
        }
        if (studentId != null) {
            return projectRepository.findByStudentIdOrderByIdAsc(studentId);
        }
        if (status != null) {
            return projectRepository.findByStatusOrderByIdAsc(status);
        }
        return projectRepository.findAll(Sort.by("id"));
    }

    public Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + id));
    }

    @Transactional
    public Project addProject(Project project) {
        Long studentId = project.getStudentId();
        String title = project.getTitle().trim();

        // BR3 - portfolio limit
        if (projectRepository.countByStudentId(studentId) >= MAX_PROJECTS_PER_STUDENT) {
            throw new BusinessRuleException("A portfolio can hold at most " + MAX_PROJECTS_PER_STUDENT
                    + " projects. Delete one before adding another.");
        }
        // BR3 - unique titles per student
        if (projectRepository.existsByStudentIdAndTitleIgnoreCase(studentId, title)) {
            throw new BusinessRuleException("This portfolio already has a project called '" + title + "'");
        }

        project.setTitle(title);
        project.setFeatured(false); // featured only through PUT /feature (BR4)
        return projectRepository.save(project);
    }

    @Transactional
    public Project setFeatured(Long id, boolean featured) {
        Project project = getProject(id);

        // BR4
        if (featured && project.getStatus() != ProjectStatus.COMPLETED) {
            throw new BusinessRuleException("Only completed projects can be featured. This one is "
                    + project.getStatus().name().replace('_', ' ').toLowerCase() + ".");
        }
        project.setFeatured(featured);
        return projectRepository.save(project);
    }

    @Transactional
    public Project updateStatus(Long id, ProjectStatus status) {
        Project project = getProject(id);
        project.setStatus(status);
        // BR4 - leaving COMPLETED removes the featured flag
        if (status != ProjectStatus.COMPLETED) {
            project.setFeatured(false);
        }
        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProject(Long id) {
        projectRepository.delete(getProject(id));
    }

    @Transactional
    public long deleteProjectsForStudent(Long studentId) {
        return projectRepository.deleteByStudentId(studentId);
    }
}
