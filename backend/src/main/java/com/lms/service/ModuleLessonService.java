package com.lms.service;

import com.lms.dto.LessonDto;
import com.lms.dto.LessonRequest;
import com.lms.dto.ModuleDto;
import com.lms.dto.ModuleRequest;
import com.lms.entity.Course;
import com.lms.entity.CourseModule;
import com.lms.entity.Lesson;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.LessonRepository;
import com.lms.repository.ModuleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModuleLessonService {

    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final CourseService courseService;

    public ModuleLessonService(ModuleRepository moduleRepository,
                               LessonRepository lessonRepository,
                               CourseService courseService) {
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.courseService = courseService;
    }

    public ModuleDto addModule(Long courseId, ModuleRequest request, String userEmail) {
        Course course = courseService.findCourseAndVerifyAccess(courseId, userEmail);

        CourseModule module = new CourseModule();
        module.setTitle(request.getTitle().trim());
        module.setOrderIndex(request.getOrderIndex());
        module.setCourse(course);

        return toModuleDto(moduleRepository.save(module));
    }

    public List<ModuleDto> getModulesByCourse(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId)
                .stream()
                .map(this::toModuleDto)
                .toList();
    }

    public void deleteModule(Long moduleId, String userEmail) {
        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + moduleId));
        courseService.findCourseAndVerifyAccess(module.getCourse().getId(), userEmail);
        moduleRepository.delete(module);
    }

    public LessonDto addLesson(Long moduleId, LessonRequest request, String userEmail) {
        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + moduleId));
        courseService.findCourseAndVerifyAccess(module.getCourse().getId(), userEmail);

        Lesson lesson = new Lesson();
        lesson.setTitle(request.getTitle().trim());
        lesson.setContent(request.getContent());
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setModule(module);

        return toLessonDto(lessonRepository.save(lesson));
    }

    public void deleteLesson(Long lessonId, String userEmail) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id: " + lessonId));
        courseService.findCourseAndVerifyAccess(lesson.getModule().getCourse().getId(), userEmail);
        lessonRepository.delete(lesson);
    }

    private ModuleDto toModuleDto(CourseModule m) {
        List<LessonDto> lessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(m.getId())
                .stream()
                .map(this::toLessonDto)
                .toList();
        return new ModuleDto(m.getId(), m.getTitle(), m.getOrderIndex(), m.getCourse().getId(), lessons);
    }

    private LessonDto toLessonDto(Lesson l) {
        return new LessonDto(
                l.getId(),
                l.getTitle(),
                l.getContent(),
                l.getVideoUrl(),
                l.getOrderIndex(),
                l.getModule().getId()
        );
    }
}
