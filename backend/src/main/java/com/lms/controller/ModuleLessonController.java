package com.lms.controller;

import com.lms.dto.LessonDto;
import com.lms.dto.LessonRequest;
import com.lms.dto.ModuleDto;
import com.lms.dto.ModuleRequest;
import com.lms.service.ModuleLessonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class ModuleLessonController {

    private final ModuleLessonService moduleLessonService;

    public ModuleLessonController(ModuleLessonService moduleLessonService) {
        this.moduleLessonService = moduleLessonService;
    }

    @PostMapping("/api/instructor/courses/{courseId}/modules")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ModuleDto> addModule(@PathVariable Long courseId,
                                               @Valid @RequestBody ModuleRequest request,
                                               Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(moduleLessonService.addModule(courseId, request, authentication.getName()));
    }

    @GetMapping("/api/courses/{courseId}/modules")
    public ResponseEntity<List<ModuleDto>> getModulesByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(moduleLessonService.getModulesByCourse(courseId));
    }

    @DeleteMapping("/api/instructor/modules/{moduleId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<Map<String, String>> deleteModule(@PathVariable Long moduleId,
                                                            Authentication authentication) {
        moduleLessonService.deleteModule(moduleId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Module deleted successfully"));
    }

    @PostMapping("/api/instructor/modules/{moduleId}/lessons")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<LessonDto> addLesson(@PathVariable Long moduleId,
                                               @Valid @RequestBody LessonRequest request,
                                               Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(moduleLessonService.addLesson(moduleId, request, authentication.getName()));
    }

    @DeleteMapping("/api/instructor/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<Map<String, String>> deleteLesson(@PathVariable Long lessonId,
                                                            Authentication authentication) {
        moduleLessonService.deleteLesson(lessonId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Lesson deleted successfully"));
    }
}
