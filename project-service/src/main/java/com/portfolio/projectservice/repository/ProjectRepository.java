package com.portfolio.projectservice.repository;

import com.portfolio.projectservice.model.Project;
import com.portfolio.projectservice.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Query methods derived from their names by Spring Data JPA. */
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStudentIdOrderByIdAsc(Long studentId);

    List<Project> findByStudentIdAndStatusOrderByIdAsc(Long studentId, ProjectStatus status);

    List<Project> findByStatusOrderByIdAsc(ProjectStatus status);

    long countByStudentId(Long studentId);

    boolean existsByStudentIdAndTitleIgnoreCase(Long studentId, String title);

    long deleteByStudentId(Long studentId);
}
