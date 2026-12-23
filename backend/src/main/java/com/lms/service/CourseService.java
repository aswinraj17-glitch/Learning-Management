package com.lms.service;

import com.lms.dto.CourseDto;
import com.lms.dto.CourseRequest;
import com.lms.entity.Course;
import com.lms.entity.User;
import com.lms.exception.BadRequestException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.CourseRepository;
import com.lms.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class CourseService {

    private static final Set<String> VALID_STATUSES = Set.of("DRAFT", "PUBLISHED", "ARCHIVED");

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseService(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public CourseDto createCourse(CourseRequest request, String instructorEmail) {
        User instructor = findUserByEmail(instructorEmail);

        Course course = new Course();
        course.setTitle(request.getTitle().trim());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        course.setStatus("DRAFT");
        course.setInstructor(instructor);

        return toDto(courseRepository.save(course));
    }

    public List<CourseDto> getInstructorCourses(String instructorEmail) {
        User instructor = findUserByEmail(instructorEmail);
        return courseRepository.findByInstructorId(instructor.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    public CourseDto updateCourse(Long courseId, CourseRequest request, String userEmail) {
        Course course = findCourseAndVerifyAccess(courseId, userEmail);
        course.setTitle(request.getTitle().trim());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        return toDto(courseRepository.save(course));
    }

    public CourseDto updateCourseStatus(Long courseId, String status, String userEmail) {
        if (status == null || !VALID_STATUSES.contains(status.trim().toUpperCase())) {
            throw new BadRequestException("Invalid status. Allowed: DRAFT, PUBLISHED, ARCHIVED");
        }
        Course course = findCourseAndVerifyAccess(courseId, userEmail);
        course.setStatus(status.trim().toUpperCase());
        return toDto(courseRepository.save(course));
    }

    public void deleteCourse(Long courseId, String userEmail) {
        Course course = findCourseAndVerifyAccess(courseId, userEmail);
        courseRepository.delete(course);
    }

    public List<CourseDto> getAllCoursesForAdmin() {
        return courseRepository.findAll().stream().map(this::toDto).toList();
    }

    public Course findCourseAndVerifyAccess(Long courseId, String userEmail) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        User user = findUserByEmail(userEmail);

        boolean isAdmin = "ROLE_ADMIN".equals(user.getRole().getName());
        boolean isOwner = course.getInstructor().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You can only manage your own courses");
        }
        return course;
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    public CourseDto toDto(Course c) {
        return new CourseDto(
                c.getId(),
                c.getTitle(),
                c.getDescription(),
                c.getCategory(),
                c.getStatus(),
                c.getInstructor().getId(),
                c.getInstructor().getFullName(),
                c.getCreatedAt()
        );
    }
}
