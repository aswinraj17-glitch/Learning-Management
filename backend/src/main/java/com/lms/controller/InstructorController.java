package com.lms.controller;

import com.lms.entity.User;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/instructor")
@PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
public class InstructorController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public InstructorController(UserRepository userRepository,
                                CourseRepository courseRepository,
                                EnrollmentRepository enrollmentRepository) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(Authentication authentication) {
        User instructor = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));

        long totalCourses = courseRepository.countByInstructorId(instructor.getId());
        long publishedCourses = courseRepository.countByInstructorIdAndStatus(instructor.getId(), "PUBLISHED");
        long totalEnrolledLearners = enrollmentRepository.countByCourseInstructorId(instructor.getId());

        return ResponseEntity.ok(Map.of(
                "instructorId", instructor.getId(),
                "fullName", instructor.getFullName(),
                "email", instructor.getEmail(),
                "totalCourses", totalCourses,
                "publishedCourses", publishedCourses,
                "totalEnrolledLearners", totalEnrolledLearners
        ));
    }
}
