import React, { useEffect, useState } from 'react'
import { getAdminStats, getAllUsers, toggleUserActive } from '../services/adminService'
import { deleteCourse, getAllCoursesAdmin, updateCourseStatus } from '../services/courseService'

function AdminDashboard() {
  const [stats, setStats] = useState(null)
  const [users, setUsers] = useState([])
  const [courses, setCourses] = useState([])
  const [roleFilter, setRoleFilter] = useState('')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadData = async (filter = roleFilter) => {
    try {
      setError('')
      const [statsRes, usersRes, coursesRes] = await Promise.all([
        getAdminStats(),
        getAllUsers(filter),
        getAllCoursesAdmin()
      ])
      setStats(statsRes.data)
      setUsers(usersRes.data)
      setCourses(coursesRes.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load admin data')
    }
  }

  useEffect(() => {
    loadData('')
  }, [])

  const handleFilterChange = (e) => {
    const value = e.target.value
    setRoleFilter(value)
    loadData(value)
  }

  const handleToggleActive = async (userId) => {
    try {
      setMessage('')
      setError('')
      const res = await toggleUserActive(userId)
      setMessage(`User ${res.data.email} is now ${res.data.active ? 'Active' : 'Inactive'}.`)
      loadData(roleFilter)
    } catch (err) {
      setError(err.response?.data?.message || 'Action failed')
    }
  }

  const handleCourseStatus = async (courseId, status) => {
    try {
      setMessage('')
      setError('')
      await updateCourseStatus(courseId, status)
      setMessage(`Course status updated to ${status}.`)
      loadData(roleFilter)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update course status')
    }
  }

  const handleDeleteCourse = async (courseId) => {
    try {
      setMessage('')
      setError('')
      await deleteCourse(courseId)
      setMessage('Course deleted.')
      loadData(roleFilter)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete course')
    }
  }

  return (
    <div className="container py-4">
      <h2 className="mb-4">Platform Admin Dashboard</h2>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      {stats && (
        <div className="row g-3 mb-4">
          <div className="col-6 col-md">
            <div className="card text-center p-3 shadow-sm">
              <div className="text-muted small">Total Users</div>
              <div className="fs-3 fw-bold">{stats.totalUsers}</div>
            </div>
          </div>
          <div className="col-6 col-md">
            <div className="card text-center p-3 shadow-sm">
              <div className="text-muted small">Active Users</div>
              <div className="fs-3 fw-bold text-success">{stats.activeUsers}</div>
            </div>
          </div>
          <div className="col-6 col-md">
            <div className="card text-center p-3 shadow-sm">
              <div className="text-muted small">Instructors</div>
              <div className="fs-3 fw-bold text-primary">{stats.totalInstructors}</div>
            </div>
          </div>
          <div className="col-6 col-md">
            <div className="card text-center p-3 shadow-sm">
              <div className="text-muted small">Learners</div>
              <div className="fs-3 fw-bold text-info">{stats.totalLearners}</div>
            </div>
          </div>
          <div className="col-12 col-md">
            <div className="card text-center p-3 shadow-sm">
              <div className="text-muted small">Total Courses</div>
              <div className="fs-3 fw-bold text-secondary">{courses.length}</div>
            </div>
          </div>
        </div>
      )}

      <div className="card shadow-sm mb-4">
        <div className="card-header d-flex flex-wrap justify-content-between align-items-center gap-2">
          <h5 className="mb-0">User Management</h5>
          <select
            className="form-select w-auto"
            value={roleFilter}
            onChange={handleFilterChange}
          >
            <option value="">All Roles</option>
            <option value="ROLE_INSTRUCTOR">Instructors</option>
            <option value="ROLE_LEARNER">Learners</option>
            <option value="ROLE_EVALUATOR">Evaluators</option>
            <option value="ROLE_ADMIN">Admins</option>
          </select>
        </div>

        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th>Full Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td>{u.fullName}</td>
                  <td>{u.email}</td>
                  <td><span className="badge bg-secondary">{u.role}</span></td>
                  <td>
                    <span className={`badge ${u.active ? 'bg-success' : 'bg-danger'}`}>
                      {u.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td>
                    <button
                      className={`btn btn-sm ${u.active ? 'btn-outline-danger' : 'btn-outline-success'}`}
                      onClick={() => handleToggleActive(u.id)}
                    >
                      {u.active ? 'Deactivate' : 'Activate'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card shadow-sm">
        <div className="card-header">
          <h5 className="mb-0">Course Management</h5>
        </div>
        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th>Title</th>
                <th>Instructor</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {courses.map((c) => (
                <tr key={c.id}>
                  <td>{c.title}</td>
                  <td>{c.instructorName}</td>
                  <td>
                    <span className={`badge ${c.status === 'PUBLISHED' ? 'bg-success' : 'bg-secondary'}`}>
                      {c.status}
                    </span>
                  </td>
                  <td className="d-flex gap-1">
                    {c.status !== 'PUBLISHED' && (
                      <button
                        className="btn btn-sm btn-outline-success"
                        onClick={() => handleCourseStatus(c.id, 'PUBLISHED')}
                      >
                        Publish
                      </button>
                    )}
                    {c.status !== 'ARCHIVED' && (
                      <button
                        className="btn btn-sm btn-outline-secondary"
                        onClick={() => handleCourseStatus(c.id, 'ARCHIVED')}
                      >
                        Archive
                      </button>
                    )}
                    <button
                      className="btn btn-sm btn-outline-danger"
                      onClick={() => handleDeleteCourse(c.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
              {courses.length === 0 && (
                <tr>
                  <td colSpan="4" className="text-center text-muted py-3">
                    No courses found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}

export default AdminDashboard
