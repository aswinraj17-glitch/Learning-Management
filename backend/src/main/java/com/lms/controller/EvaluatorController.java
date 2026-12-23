package com.lms.controller;

import com.lms.dto.CourseAssessmentSummaryDto;
import com.lms.dto.QuizResultDto;
import com.lms.service.EvaluatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/evaluator")
@PreAuthorize("hasAnyRole('EVALUATOR', 'ADMIN')")
public class EvaluatorController {

    private final EvaluatorService evaluatorService;

    public EvaluatorController(EvaluatorService evaluatorService) {
        this.evaluatorService = evaluatorService;
    }

    @GetMapping("/results")
    public ResponseEntity<List<QuizResultDto>> getAssessmentResults(@RequestParam(required = false) Long courseId) {
        return ResponseEntity.ok(evaluatorService.getAllAssessmentResults(courseId));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<CourseAssessmentSummaryDto>> getCourseAssessments() {
        return ResponseEntity.ok(evaluatorService.getCourseAssessmentSummaries());
    }
}
