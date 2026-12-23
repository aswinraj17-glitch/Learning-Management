import api from './api'

export const getCourseModules = (courseId) => api.get(`/courses/${courseId}/modules`)
export const addModule = (courseId, data) => api.post(`/instructor/courses/${courseId}/modules`, data)
export const deleteModule = (moduleId) => api.delete(`/instructor/modules/${moduleId}`)
export const addLesson = (moduleId, data) => api.post(`/instructor/modules/${moduleId}/lessons`, data)
export const deleteLesson = (lessonId) => api.delete(`/instructor/lessons/${lessonId}`)
