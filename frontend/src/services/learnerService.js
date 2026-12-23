import api from './api'

export const browsePublishedCourses = (search) =>
  api.get('/courses/published', { params: search ? { search } : {} })
export const enrollInCourse = (courseId) => api.post(`/learner/courses/${courseId}/enroll`)
export const getMyEnrollments = () => api.get('/learner/enrollments')
