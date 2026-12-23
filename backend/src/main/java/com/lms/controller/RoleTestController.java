package com.lms.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RoleTestController {

    @GetMapping("/api/admin/ping")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> adminPing() {
        return ResponseEntity.ok(Map.of("message", "Welcome, Platform Admin!"));
    }

    @GetMapping("/api/instructor/ping")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<Map<String, String>> instructorPing() {
        return ResponseEntity.ok(Map.of("message", "Welcome, Instructor!"));
    }

    @GetMapping("/api/learner/ping")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<Map<String, String>> learnerPing() {
        return ResponseEntity.ok(Map.of("message", "Welcome, Learner!"));
    }

    @GetMapping("/api/evaluator/ping")
    @PreAuthorize("hasAnyRole('EVALUATOR', 'ADMIN')")
    public ResponseEntity<Map<String, String>> evaluatorPing() {
        return ResponseEntity.ok(Map.of("message", "Welcome, Evaluator!"));
    }
}
