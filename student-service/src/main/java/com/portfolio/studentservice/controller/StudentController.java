package com.portfolio.studentservice.controller;

import com.portfolio.studentservice.dto.PortfolioSummary;
import com.portfolio.studentservice.model.Student;
import com.portfolio.studentservice.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST API of the Student Service - http://localhost:8081/api/students
 * Every request needs the X-API-KEY header (checked by ApiKeyInterceptor).
 */
// Lets the React app on port 5173 call this controller (WebConfig adds the same rule
// for the 401 answers that ApiKeyInterceptor sends before a controller is reached).
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // GET /api/students   ?department=Computer Science   or   ?email=anirudh@example.com
    @GetMapping
    public List<Student> getStudents(@RequestParam(required = false) String department,
                                     @RequestParam(required = false) String email) {
        if (email != null) {
            return studentService.findByEmail(email).map(List::of).orElse(List.of());
        }
        if (department != null) {
            return studentService.getStudentsByDepartment(department);
        }
        return studentService.getAllStudents();
    }

    // GET /api/students/1
    @GetMapping("/{id}")
    public Student getStudent(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    // POST /api/students
    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(student));
    }

    // PUT /api/students/1
    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        return studentService.updateStudent(id, student);
    }

    // DELETE /api/students/1  (also removes the student's projects in the Project Service)
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteStudent(@PathVariable Long id) {
        boolean projectsRemoved = studentService.deleteStudent(id);
        return Map.of("deleted", id, "projectsRemoved", projectsRemoved);
    }

    // GET /api/students/1/portfolio  (combines this service + the Project Service)
    @GetMapping("/{id}/portfolio")
    public PortfolioSummary getPortfolio(@PathVariable Long id) {
        return studentService.getPortfolioSummary(id);
    }
}
