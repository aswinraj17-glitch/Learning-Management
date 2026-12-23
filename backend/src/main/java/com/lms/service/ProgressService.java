package com.lms.service;

import com.lms.dto.CourseProgressDto;
import com.lms.dto.LearnerProgressSummaryDto;
import com.lms.entity.Enrollment;
import com.lms.entity.Lesson;
import com.lms.entity.Progress;
import com.lms.entity.User;
import com.lms.exception.BadRequestException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.LessonRepository;
import com.lms.repository.ProgressRepository;
import com.lms.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProgressService {

    private final ProgressRepository progressRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    public ProgressService(ProgressRepository progressRepository,
                           LessonRepository lessonRepository,
                           EnrollmentRepository enrollmentRepository,
                           UserRepository userRepository,
                           CourseService courseService) {
        this.progressRepository = progressRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
    }

    public CourseProgressDto markLessonCompleted(Long lessonId, String learnerEmail) {
        User learner = userRepository.findByEmail(learnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found"));
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + lessonId));

        Long courseId = lesson.getModule().getCourse().getId();
        if (!enrollmentRepository.existsByLearnerIdAndCourseId(learner.getId(), courseId)) {
            throw new BadRequestException("You must enroll in this course before completing lessons");
        }

        if (!progressRepository.existsByLearnerIdAndLessonId(learner.getId(), lessonId)) {
            Progress progress = new Progress();
            progress.setLearner(learner);
            progress.setLesson(lesson);
            progress.setCompleted(true);
            progressRepository.save(progress);
        }

        return getCourseProgress(courseId, learnerEmail);
    }

    public CourseProgressDto getCourseProgress(Long courseId, String learnerEmail) {
        User learner = userRepository.findByEmail(learnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found"));

        long totalLessons = lessonRepository.countByModuleCourseId(courseId);
        List<Long> completedIds = progressRepository
                .findByLearnerIdAndLessonModuleCourseId(learner.getId(), courseId)
                .stream()
                .map(p -> p.getLesson().getId())
                .toList();

        long completedLessons = completedIds.size();
        double percentage = computePercentage(completedLessons, totalLessons);

        return new CourseProgressDto(courseId, totalLessons, completedLessons, percentage, completedIds);
    }

    public List<CourseProgressDto> getAllEnrolledProgress(String learnerEmail) {
        User learner = userRepository.findByEmail(learnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found"));
        return enrollmentRepository.findByLearnerId(learner.getId())
                .stream()
                .map(e -> getCourseProgress(e.getCourse().getId(), learnerEmail))
                .toList();
    }

    public List<LearnerProgressSummaryDto> getCourseLearnerProgressForInstructor(Long courseId, String instructorEmail) {
        courseService.findCourseAndVerifyAccess(courseId, instructorEmail);
        long totalLessons = lessonRepository.countByModuleCourseId(courseId);

        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        return enrollments.stream().map(e -> {
            User learner = e.getLearner();
            long completed = progressRepository.countByLearnerIdAndLessonModuleCourseId(learner.getId(), courseId);
            double percentage = computePercentage(completed, totalLessons);
            return new LearnerProgressSummaryDto(
                    learner.getId(),
                    learner.getFullName(),
                    learner.getEmail(),
                    e.getCourse().getId(),
                    e.getCourse().getTitle(),
                    totalLessons,
                    completed,
                    percentage
            );
        }).toList();
    }

    private double computePercentage(long completed, long total) {
        return total == 0 ? 0.0 : Math.round((completed * 100.0 / total) * 100.0) / 100.0;
    }
}
