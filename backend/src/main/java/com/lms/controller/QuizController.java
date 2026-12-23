package com.lms.controller;

import com.lms.dto.QuestionDto;
import com.lms.dto.QuestionRequest;
import com.lms.dto.QuizResultDto;
import com.lms.dto.QuizSubmitRequest;
import com.lms.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/api/instructor/courses/{courseId}/questions")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<QuestionDto> addQuestion(@PathVariable Long courseId,
                                                   @Valid @RequestBody QuestionRequest request,
                                                   Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizService.addQuestion(courseId, request, authentication.getName()));
    }

    @GetMapping("/api/instructor/courses/{courseId}/questions")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<List<QuestionDto>> getInstructorQuestions(@PathVariable Long courseId,
                                                                    Authentication authentication) {
        return ResponseEntity.ok(quizService.getQuestionsForInstructor(courseId, authentication.getName()));
    }

    @DeleteMapping("/api/instructor/questions/{questionId}")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<Map<String, String>> deleteQuestion(@PathVariable Long questionId,
                                                              Authentication authentication) {
        quizService.deleteQuestion(questionId, authentication.getName());
        return ResponseEntity.ok(Map.of("message", "Question deleted successfully"));
    }

    @GetMapping("/api/learner/courses/{courseId}/quiz")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<List<QuestionDto>> getQuizForLearner(@PathVariable Long courseId) {
        return ResponseEntity.ok(quizService.getQuestionsForLearner(courseId));
    }

    @PostMapping("/api/learner/courses/{courseId}/quiz/submit")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<QuizResultDto> submitQuiz(@PathVariable Long courseId,
                                                    @RequestBody QuizSubmitRequest request,
                                                    Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizService.submitQuiz(courseId, request, authentication.getName()));
    }

    @GetMapping("/api/learner/quiz-attempts")
    @PreAuthorize("hasRole('LEARNER')")
    public ResponseEntity<List<QuizResultDto>> getMyQuizAttempts(@RequestParam(required = false) Long courseId,
                                                                 Authentication authentication) {
        return ResponseEntity.ok(quizService.getLearnerAttemptHistory(authentication.getName(), courseId));
    }

    @GetMapping("/api/instructor/courses/{courseId}/quiz-attempts")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<List<QuizResultDto>> getCourseQuizAttempts(@PathVariable Long courseId,
                                                                     Authentication authentication) {
        return ResponseEntity.ok(
                quizService.getCourseQuizAttemptsForInstructor(courseId, authentication.getName())
        );
    }
}
