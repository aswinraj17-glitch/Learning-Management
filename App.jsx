import React from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import Navbar from './components/Navbar'
import ProtectedRoute from './components/ProtectedRoute'
import AdminDashboard from './dashboards/AdminDashboard'
import EvaluatorDashboard from './dashboards/EvaluatorDashboard'
import InstructorDashboard from './dashboards/InstructorDashboard'
import LearnerDashboard from './dashboards/LearnerDashboard'
import CourseLearningPage from './pages/CourseLearningPage'
import Login from './pages/Login'
import QuizPage from './pages/QuizPage'
import Register from './pages/Register'
import Unauthorized from './pages/Unauthorized'

function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/unauthorized" element={<Unauthorized />} />

        <Route
          path="/admin"
          element={
            <ProtectedRoute allowedRoles={['ROLE_ADMIN']}>
              <AdminDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/instructor"
          element={
            <ProtectedRoute allowedRoles={['ROLE_INSTRUCTOR', 'ROLE_ADMIN']}>
              <InstructorDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/learner"
          element={
            <ProtectedRoute allowedRoles={['ROLE_LEARNER']}>
              <LearnerDashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/learner/courses/:courseId"
          element={
            <ProtectedRoute allowedRoles={['ROLE_LEARNER']}>
              <CourseLearningPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/learner/courses/:courseId/quiz"
          element={
            <ProtectedRoute allowedRoles={['ROLE_LEARNER']}>
              <QuizPage />
            </ProtectedRoute>
          }
        />

        <Route
          path="/evaluator"
          element={
            <ProtectedRoute allowedRoles={['ROLE_EVALUATOR', 'ROLE_ADMIN']}>
              <EvaluatorDashboard />
            </ProtectedRoute>
          }
        />

        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
