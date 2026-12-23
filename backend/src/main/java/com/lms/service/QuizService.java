package com.lms.service;

import com.lms.dto.OptionDto;
import com.lms.dto.QuestionDto;
import com.lms.dto.QuestionRequest;
import com.lms.dto.QuizResultDto;
import com.lms.dto.QuizSubmitRequest;
import com.lms.entity.Answer;
import com.lms.entity.Course;
import com.lms.entity.Option;
import com.lms.entity.Question;
import com.lms.entity.QuizAttempt;
import com.lms.entity.User;
import com.lms.exception.BadRequestException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.OptionRepository;
import com.lms.repository.QuestionRepository;
import com.lms.repository.QuizAttemptRepository;
import com.lms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuizService {

    private final QuestionRepository questionRepository;
    private final OptionRepository optionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    public QuizService(QuestionRepository questionRepository,
                       OptionRepository optionRepository,
                       QuizAttemptRepository quizAttemptRepository,
                       CourseRepository courseRepository,
                       EnrollmentRepository enrollmentRepository,
                       UserRepository userRepository,
                       CourseService courseService) {
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
    }

    public QuestionDto addQuestion(Long courseId, QuestionRequest request, String instructorEmail) {
        Course course = courseService.findCourseAndVerifyAccess(courseId, instructorEmail);

        if (request.getOptions() == null || request.getOptions().size() < 2) {
            throw new BadRequestException("Please provide at least 2 options");
        }
        long correctCount = request.getOptions().stream().filter(QuestionRequest.OptionItem::isCorrect).count();
        if (correctCount != 1) {
            throw new BadRequestException("Exactly one option must be marked as correct");
        }

        Question question = new Question();
        question.setCourse(course);
        question.setQuestionText(request.getQuestionText().trim());
        question.setMarks(request.getMarks() > 0 ? request.getMarks() : 1);

        for (QuestionRequest.OptionItem item : request.getOptions()) {
            Option opt = new Option();
            opt.setQuestion(question);
            opt.setOptionText(item.getOptionText().trim());
            opt.setCorrect(item.isCorrect());
            question.getOptions().add(opt);
        }

        return toDto(questionRepository.save(question), true);
    }

    public List<QuestionDto> getQuestionsForInstructor(Long courseId, String instructorEmail) {
        courseService.findCourseAndVerifyAccess(courseId, instructorEmail);
        return questionRepository.findByCourseId(courseId)
                .stream()
                .map(q -> toDto(q, true))
                .toList();
    }

    public List<QuestionDto> getQuestionsForLearner(Long courseId) {
        return questionRepository.findByCourseId(courseId)
                .stream()
                .map(q -> toDto(q, false))
                .toList();
    }

    public void deleteQuestion(Long questionId, String instructorEmail) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + questionId));
        courseService.findCourseAndVerifyAccess(question.getCourse().getId(), instructorEmail);
        questionRepository.delete(question);
    }

    @Transactional
    public QuizResultDto submitQuiz(Long courseId, QuizSubmitRequest request, String learnerEmail) {
        User learner = userRepository.findByEmail(learnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        if (!enrollmentRepository.existsByLearnerIdAndCourseId(learner.getId(), courseId)) {
            throw new BadRequestException("You must enroll in this course before taking the quiz");
        }

        List<Question> questions = questionRepository.findByCourseId(courseId);
        if (questions.isEmpty()) {
            throw new BadRequestException("This course does not have any quiz questions yet");
        }

        Map<Long, Long> selectedMap = new HashMap<>();
        if (request.getAnswers() != null) {
            for (QuizSubmitRequest.AnswerItem item : request.getAnswers()) {
                selectedMap.put(item.getQuestionId(), item.getSelectedOptionId());
            }
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setLearner(learner);
        attempt.setCourse(course);

        int score = 0;
        int totalMarks = 0;

        for (Question q : questions) {
            totalMarks += q.getMarks();
            Long selectedOptionId = selectedMap.get(q.getId());
            Option selectedOption = selectedOptionId != null
                    ? optionRepository.findById(selectedOptionId).orElse(null)
                    : null;

            boolean isCorrect = selectedOption != null
                    && selectedOption.getQuestion().getId().equals(q.getId())
                    && selectedOption.isCorrect();

            if (isCorrect) {
                score += q.getMarks();
            }

            Answer answer = new Answer();
            answer.setAttempt(attempt);
            answer.setQuestion(q);
            answer.setSelectedOption(selectedOption);
            answer.setCorrect(isCorrect);
            attempt.getAnswers().add(answer);
        }

        double percentage = totalMarks == 0 ? 0.0 : Math.round((score * 100.0 / totalMarks) * 100.0) / 100.0;
        attempt.setScore(score);
        attempt.setTotalMarks(totalMarks);
        attempt.setPercentage(percentage);

        return toResultDto(quizAttemptRepository.save(attempt));
    }

    public List<QuizResultDto> getLearnerAttemptHistory(String learnerEmail, Long courseId) {
        User learner = userRepository.findByEmail(learnerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found"));
        List<QuizAttempt> attempts = (courseId != null)
                ? quizAttemptRepository.findByLearnerIdAndCourseIdOrderByAttemptedAtDesc(learner.getId(), courseId)
                : quizAttemptRepository.findByLearnerIdOrderByAttemptedAtDesc(learner.getId());
        return attempts.stream().map(this::toResultDto).toList();
    }

    public List<QuizResultDto> getCourseQuizAttemptsForInstructor(Long courseId, String instructorEmail) {
        courseService.findCourseAndVerifyAccess(courseId, instructorEmail);
        return quizAttemptRepository.findByCourseIdOrderByAttemptedAtDesc(courseId)
                .stream()
                .map(this::toResultDto)
                .toList();
    }

    public QuizResultDto toResultDto(QuizAttempt a) {
        return new QuizResultDto(
                a.getId(),
                a.getCourse().getId(),
                a.getCourse().getTitle(),
                a.getLearner().getId(),
                a.getLearner().getFullName(),
                a.getScore(),
                a.getTotalMarks(),
                a.getPercentage(),
                a.getAttemptedAt()
        );
    }

    private QuestionDto toDto(Question q, boolean includeCorrectFlag) {
        List<OptionDto> optionDtos = q.getOptions().stream()
                .map(o -> new OptionDto(
                        o.getId(),
                        o.getOptionText(),
                        includeCorrectFlag ? o.isCorrect() : null
                ))
                .toList();
        return new QuestionDto(q.getId(), q.getCourse().getId(), q.getQuestionText(), q.getMarks(), optionDtos);
    }
}
