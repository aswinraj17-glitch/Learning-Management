package com.lms.controller;

import com.lms.dto.CourseDto;
import com.lms.dto.EnrollmentDto;
import com.lms.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/api/courses/published")
    public ResponseEntity<List<CourseDto>> browsePublishedCourses(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(enrollmentService.browsePublishedCourses(search));
    }

    @PostMapping("/api/learner/courses/{courseId}/enroll")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<EnrollmentDto> enroll(@PathVariable Long courseId, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enroll(courseId, authentication.getName()));
    }

    @GetMapping("/api/learner/enrollments")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<List<EnrollmentDto>> getMyEnrollments(Authentication authentication) {
        return ResponseEntity.ok(enrollmentService.getMyEnrollments(authentication.getName()));
    }

    @GetMapping("/api/instructor/courses/{courseId}/enrollments")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<List<EnrollmentDto>> getCourseEnrollments(@PathVariable Long courseId,
                                                                      Authentication authentication) {
        return ResponseEntity.ok(
                enrollmentService.getCourseEnrollmentsForInstructor(courseId, authentication.getName())
        );
    }
}
