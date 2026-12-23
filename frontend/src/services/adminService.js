import api from './api'

export const getAdminStats = () => api.get('/admin/stats')
export const getAllUsers = (role) => api.get('/admin/users', { params: role ? { role } : {} })
export const toggleUserActive = (userId) => api.patch(`/admin/users/${userId}/toggle-active`)
export const updateUserRole = (userId, role) => api.patch(`/admin/users/${userId}/role`, { role })
