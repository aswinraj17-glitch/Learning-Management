import api from './api'

export const getAssessmentResults = (courseId) =>
  api.get('/evaluator/results', { params: courseId ? { courseId } : {} })
export const getCourseAssessments = () => api.get('/evaluator/courses')
