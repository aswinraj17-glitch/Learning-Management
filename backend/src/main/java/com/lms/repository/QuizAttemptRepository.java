package com.lms.repository;

import com.lms.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByLearnerIdOrderByAttemptedAtDesc(Long learnerId);
    List<QuizAttempt> findByLearnerIdAndCourseIdOrderByAttemptedAtDesc(Long learnerId, Long courseId);
    List<QuizAttempt> findByCourseIdOrderByAttemptedAtDesc(Long courseId);
    List<QuizAttempt> findAllByOrderByAttemptedAtDesc();
}
