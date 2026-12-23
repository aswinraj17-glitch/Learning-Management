import api from './api'

export const getInstructorQuestions = (courseId) => api.get(`/instructor/courses/${courseId}/questions`)
export const addQuestion = (courseId, data) => api.post(`/instructor/courses/${courseId}/questions`, data)
export const deleteQuestion = (questionId) => api.delete(`/instructor/questions/${questionId}`)
export const getLearnerQuiz = (courseId) => api.get(`/learner/courses/${courseId}/quiz`)
export const submitQuiz = (courseId, answers) => api.post(`/learner/courses/${courseId}/quiz/submit`, { answers })
export const getMyQuizAttempts = (courseId) =>
  api.get('/learner/quiz-attempts', { params: courseId ? { courseId } : {} })
export const getCourseQuizAttempts = (courseId) => api.get(`/instructor/courses/${courseId}/quiz-attempts`)
