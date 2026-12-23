package com.lms.service;

import com.lms.dto.QuizResultDto;
import com.lms.dto.QuizSubmitRequest;
import com.lms.entity.*;
import com.lms.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock private QuestionRepository questionRepository;
    @Mock private OptionRepository optionRepository;
    @Mock private QuizAttemptRepository quizAttemptRepository;
    @Mock private CourseRepository courseRepository;
    @Mock private EnrollmentRepository enrollmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private CourseService courseService;

    @InjectMocks
    private QuizService quizService;

    @Test
    void submitQuiz_calculatesScoreAndPercentageCorrectly() {
        User learner = new User();
        learner.setId(1L);
        learner.setFullName("Alice");
        learner.setEmail("alice@lms.com");

        Course course = new Course();
        course.setId(10L);
        course.setTitle("Java Basics");

        Question q1 = new Question();
        q1.setId(100L);
        q1.setCourse(course);
        q1.setMarks(2);

        Option correctOpt = new Option();
        correctOpt.setId(200L);
        correctOpt.setQuestion(q1);
        correctOpt.setCorrect(true);

        when(userRepository.findByEmail("alice@lms.com")).thenReturn(Optional.of(learner));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByLearnerIdAndCourseId(1L, 10L)).thenReturn(true);
        when(questionRepository.findByCourseId(10L)).thenReturn(List.of(q1));
        when(optionRepository.findById(200L)).thenReturn(Optional.of(correctOpt));
        when(quizAttemptRepository.save(any(QuizAttempt.class))).thenAnswer(inv -> {
            QuizAttempt attempt = inv.getArgument(0);
            attempt.setId(1L);
            return attempt;
        });

        QuizSubmitRequest.AnswerItem item = new QuizSubmitRequest.AnswerItem();
        item.setQuestionId(100L);
        item.setSelectedOptionId(200L);

        QuizSubmitRequest req = new QuizSubmitRequest();
        req.setAnswers(List.of(item));

        QuizResultDto result = quizService.submitQuiz(10L, req, "alice@lms.com");

        assertEquals(2, result.getScore());
        assertEquals(2, result.getTotalMarks());
        assertEquals(100.0, result.getPercentage());
    }
}
