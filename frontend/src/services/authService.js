import api from './api'

export const loginUser = (data) => api.post('/auth/login', data)
export const registerUser = (data) => api.post('/auth/register', data)

export const logoutUser = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
}

export const getStoredUser = () => {
  const raw = localStorage.getItem('user')
  return raw ? JSON.parse(raw) : null
}

export const getDashboardPathByRole = (role) => {
  switch (role) {
    case 'ROLE_ADMIN':
      return '/admin'
    case 'ROLE_INSTRUCTOR':
      return '/instructor'
    case 'ROLE_EVALUATOR':
      return '/evaluator'
    case 'ROLE_LEARNER':
    default:
      return '/learner'
  }
}
