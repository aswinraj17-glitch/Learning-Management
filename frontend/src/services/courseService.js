import api from './api'

export const getMyCourses = () => api.get('/instructor/courses')
export const createCourse = (data) => api.post('/instructor/courses', data)
export const updateCourse = (id, data) => api.put(`/instructor/courses/${id}`, data)
export const updateCourseStatus = (id, status) => api.patch(`/instructor/courses/${id}/status`, { status })
export const deleteCourse = (id) => api.delete(`/instructor/courses/${id}`)
export const getAllCoursesAdmin = () => api.get('/admin/courses')
