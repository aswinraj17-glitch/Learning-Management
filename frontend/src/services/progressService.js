import api from './api'

export const completeLesson = (lessonId) => api.post(`/learner/lessons/${lessonId}/complete`)
export const getCourseProgress = (courseId) => api.get(`/learner/courses/${courseId}/progress`)
export const getAllMyProgress = () => api.get('/learner/progress')
export const getCourseLearnerProgress = (courseId) => api.get(`/instructor/courses/${courseId}/progress`)
