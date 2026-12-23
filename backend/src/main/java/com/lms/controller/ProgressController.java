package com.lms.controller;

import com.lms.dto.CourseProgressDto;
import com.lms.dto.LearnerProgressSummaryDto;
import com.lms.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @PostMapping("/api/learner/lessons/{lessonId}/complete")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<CourseProgressDto> completeLesson(@PathVariable Long lessonId,
                                                            Authentication authentication) {
        return ResponseEntity.ok(progressService.markLessonCompleted(lessonId, authentication.getName()));
    }

    @GetMapping("/api/learner/courses/{courseId}/progress")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<CourseProgressDto> getCourseProgress(@PathVariable Long courseId,
                                                               Authentication authentication) {
        return ResponseEntity.ok(progressService.getCourseProgress(courseId, authentication.getName()));
    }

    @GetMapping("/api/learner/progress")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<List<CourseProgressDto>> getAllMyProgress(Authentication authentication) {
        return ResponseEntity.ok(progressService.getAllEnrolledProgress(authentication.getName()));
    }

    @GetMapping("/api/instructor/courses/{courseId}/progress")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<List<LearnerProgressSummaryDto>> getCourseLearnerProgress(@PathVariable Long courseId,
                                                                                      Authentication authentication) {
        return ResponseEntity.ok(
                progressService.getCourseLearnerProgressForInstructor(courseId, authentication.getName())
        );
    }
}
