package com.lms.service;

import com.lms.dto.CourseAssessmentSummaryDto;
import com.lms.dto.QuizResultDto;
import com.lms.entity.Course;
import com.lms.entity.QuizAttempt;
import com.lms.repository.CourseRepository;
import com.lms.repository.QuestionRepository;
import com.lms.repository.QuizAttemptRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EvaluatorService {

    private final QuizAttemptRepository quizAttemptRepository;
    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final QuizService quizService;

    public EvaluatorService(QuizAttemptRepository quizAttemptRepository,
                            CourseRepository courseRepository,
                            QuestionRepository questionRepository,
                            QuizService quizService) {
        this.quizAttemptRepository = quizAttemptRepository;
        this.courseRepository = courseRepository;
        this.questionRepository = questionRepository;
        this.quizService = quizService;
    }

    public List<QuizResultDto> getAllAssessmentResults(Long courseId) {
        List<QuizAttempt> attempts = (courseId != null)
                ? quizAttemptRepository.findByCourseIdOrderByAttemptedAtDesc(courseId)
                : quizAttemptRepository.findAllByOrderByAttemptedAtDesc();
        return attempts.stream().map(quizService::toResultDto).toList();
    }

    public List<CourseAssessmentSummaryDto> getCourseAssessmentSummaries() {
        List<Course> courses = courseRepository.findAll();
        return courses.stream().map(c -> {
            int questionCount = questionRepository.findByCourseId(c.getId()).size();
            List<QuizAttempt> attempts = quizAttemptRepository.findByCourseIdOrderByAttemptedAtDesc(c.getId());
            int attemptCount = attempts.size();
            double avg = attemptCount == 0
                    ? 0.0
                    : Math.round(attempts.stream()
                            .mapToDouble(QuizAttempt::getPercentage)
                            .average()
                            .orElse(0.0) * 100.0) / 100.0;
            return new CourseAssessmentSummaryDto(
                    c.getId(),
                    c.getTitle(),
                    c.getInstructor().getFullName(),
                    questionCount,
                    attemptCount,
                    avg
            );
        }).toList();
    }
}
