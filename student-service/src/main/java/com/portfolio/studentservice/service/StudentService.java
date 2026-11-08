package com.portfolio.studentservice.service;

import com.portfolio.studentservice.client.ProjectServiceClient;
import com.portfolio.studentservice.dto.PortfolioSummary;
import com.portfolio.studentservice.dto.ProjectView;
import com.portfolio.studentservice.exception.BusinessRuleException;
import com.portfolio.studentservice.exception.ResourceNotFoundException;
import com.portfolio.studentservice.model.Student;
import com.portfolio.studentservice.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business layer for student profiles.
 *
 *  BR1 - A student's email must be unique.
 *  BR2 - CGPA must be 0.0 to 10.0; year of study 1 to 4.
 *  BR5 - Academic standing is worked out from the CGPA.
 *  BR6 - Profile completeness: bio, at least 3 skills, at least 1 project,
 *        at least 1 completed project (25% each). The project half comes
 *        from the Project Service.
 */
@Service
public class StudentService {

    static final double MIN_CGPA = 0.0;
    static final double MAX_CGPA = 10.0;
    static final int MIN_YEAR = 1;
    static final int MAX_YEAR = 4;

    private final StudentRepository studentRepository;
    private final ProjectServiceClient projectServiceClient;

    public StudentService(StudentRepository studentRepository, ProjectServiceClient projectServiceClient) {
        this.studentRepository = studentRepository;
        this.projectServiceClient = projectServiceClient;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Student> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartmentIgnoreCase(department);
    }

    public Optional<Student> findByEmail(String email) {
        return studentRepository.findByEmailIgnoreCase(email.trim());
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }

    @Transactional
    public Student createStudent(Student student) {
        // BR1
        if (studentRepository.existsByEmailIgnoreCase(student.getEmail().trim())) {
            throw new BusinessRuleException("A student with email " + student.getEmail() + " already exists");
        }
        // BR2
        checkAcademicLimits(student.getCgpa(), student.getYearOfStudy());

        student.setEmail(student.getEmail().trim().toLowerCase());
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, Student changes) {
        Student student = getStudentById(id);

        String newEmail = changes.getEmail().trim().toLowerCase();
        // BR1 also applies when the email is changed
        if (!newEmail.equalsIgnoreCase(student.getEmail()) && studentRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new BusinessRuleException("A student with email " + newEmail + " already exists");
        }
        // BR2
        checkAcademicLimits(changes.getCgpa(), changes.getYearOfStudy());

        student.setName(changes.getName());
        student.setEmail(newEmail);
        student.setDepartment(changes.getDepartment());
        student.setYearOfStudy(changes.getYearOfStudy());
        student.setCgpa(changes.getCgpa());
        student.setBio(changes.getBio());
        student.setSkills(changes.getSkills());
        return studentRepository.save(student);
    }

    /**
     * Deletes the profile here, then asks the Project Service to delete that student's projects.
     * Returns false if the Project Service could not be reached (the profile is still deleted).
     */
    @Transactional
    public boolean deleteStudent(Long id) {
        studentRepository.delete(getStudentById(id));
        return projectServiceClient.deleteProjectsForStudent(id);
    }

    // Not wrapped in a transaction: no database connection is held while waiting for the HTTP call
    public PortfolioSummary getPortfolioSummary(Long studentId) {
        Student student = getStudentById(studentId);

        // Remote call to the Project Service (port 8083)
        Optional<List<ProjectView>> remoteProjects = projectServiceClient.findProjectsForStudent(studentId);
        List<ProjectView> projects = remoteProjects.orElse(List.of());

        long completed = projects.stream().filter(p -> "COMPLETED".equals(p.status())).count();
        List<ProjectView> featured = projects.stream().filter(ProjectView::featured).toList();

        return new PortfolioSummary(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getDepartment(),
                student.getYearOfStudy(),
                student.getCgpa(),
                calculateAcademicStanding(student.getCgpa()),
                student.getBio(),
                List.copyOf(student.getSkills()),
                projects.size(),
                completed,
                featured,
                calculateProfileCompleteness(student, projects.size(), completed),
                remoteProjects.isPresent()
        );
    }

    /** BR5 - standing on a 10-point CGPA scale. */
    public String calculateAcademicStanding(double cgpa) {
        if (cgpa >= 8.5) {
            return "Distinction";
        } else if (cgpa >= 6.5) {
            return "First class";
        } else if (cgpa >= 5.0) {
            return "Second class";
        }
        return "Needs improvement";
    }

    /** BR6 - 25% for each completed section of the portfolio. */
    public int calculateProfileCompleteness(Student student, int projectCount, long completedCount) {
        int score = 0;
        if (student.getBio() != null && !student.getBio().isBlank()) {
            score += 25;
        }
        if (student.getSkills() != null && student.getSkills().size() >= 3) {
            score += 25;
        }
        if (projectCount > 0) {
            score += 25;
        }
        if (completedCount > 0) {
            score += 25;
        }
        return score;
    }

    private void checkAcademicLimits(Double cgpa, Integer yearOfStudy) {
        if (cgpa < MIN_CGPA || cgpa > MAX_CGPA) {
            throw new BusinessRuleException("CGPA must be between " + MIN_CGPA + " and " + MAX_CGPA);
        }
        if (yearOfStudy < MIN_YEAR || yearOfStudy > MAX_YEAR) {
            throw new BusinessRuleException("Year of study must be between " + MIN_YEAR + " and " + MAX_YEAR);
        }
    }
}
