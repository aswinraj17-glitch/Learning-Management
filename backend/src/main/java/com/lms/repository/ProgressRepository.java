package com.lms.repository;

import com.lms.entity.Progress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgressRepository extends JpaRepository<Progress, Long> {
    boolean existsByLearnerIdAndLessonId(Long learnerId, Long lessonId);
    List<Progress> findByLearnerIdAndLessonModuleCourseId(Long learnerId, Long courseId);
    long countByLearnerIdAndLessonModuleCourseId(Long learnerId, Long courseId);
}
