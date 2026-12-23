package com.lms.repository;

import com.lms.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructorId(Long instructorId);
    List<Course> findByStatus(String status);
    List<Course> findByStatusAndTitleContainingIgnoreCase(String status, String title);
    long countByInstructorId(Long instructorId);
    long countByInstructorIdAndStatus(Long instructorId, String status);
    long countByStatus(String status);
}
