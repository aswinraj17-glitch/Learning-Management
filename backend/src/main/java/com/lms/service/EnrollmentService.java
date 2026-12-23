package com.lms.service;

import com.lms.dto.CourseDto;
import com.lms.dto.EnrollmentDto;
import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.User;
import com.lms.exception.BadRequestException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             CourseRepository courseRepository,
                             UserRepository userRepository,
                             CourseService courseService) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
    }

    public List<CourseDto> browsePublishedCourses(String search) {
        List<Course> courses = (search != null && !search.isBlank())
                ? courseRepository.findByStatusAndTitleContainingIgnoreCase("PUBLISHED", search.trim())
                : courseRepository.findByStatus("PUBLISHED");
        return courses.stream().map(courseService::toDto).toList();
    }

    public EnrollmentDto enroll(Long courseId, String learnerEmail) {
        User learner = userRepository.findByEmail(learnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        if (!"PUBLISHED".equals(course.getStatus())) {
            throw new BadRequestException("You can only enroll in published courses");
        }
        if (enrollmentRepository.existsByLearnerIdAndCourseId(learner.getId(), courseId)) {
            throw new BadRequestException("You are already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setLearner(learner);
        enrollment.setCourse(course);
        return toDto(enrollmentRepository.save(enrollment));
    }

    public List<EnrollmentDto> getMyEnrollments(String learnerEmail) {
        User learner = userRepository.findByEmail(learnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found"));
        return enrollmentRepository.findByLearnerId(learner.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<EnrollmentDto> getCourseEnrollmentsForInstructor(Long courseId, String instructorEmail) {
        courseService.findCourseAndVerifyAccess(courseId, instructorEmail);
        return enrollmentRepository.findByCourseId(courseId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private EnrollmentDto toDto(Enrollment e) {
        return new EnrollmentDto(
                e.getId(),
                e.getLearner().getId(),
                e.getLearner().getFullName(),
                e.getLearner().getEmail(),
                e.getCourse().getId(),
                e.getCourse().getTitle(),
                e.getCourse().getCategory(),
                e.getCourse().getInstructor().getFullName(),
                e.getEnrolledAt()
        );
    }
}
