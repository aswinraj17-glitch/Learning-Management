import React, { useEffect, useState } from 'react'
import CourseContentManager from '../components/CourseContentManager'
import QuizBuilder from '../components/QuizBuilder'
import QuizHistoryTable from '../components/QuizHistoryTable'
import {
  createCourse,
  deleteCourse,
  getMyCourses,
  updateCourse,
  updateCourseStatus
} from '../services/courseService'
import { getInstructorDashboard } from '../services/instructorService'
import { getCourseLearnerProgress } from '../services/progressService'
import { getCourseQuizAttempts } from '../services/quizService'

function InstructorDashboard() {
  const [summary, setSummary] = useState(null)
  const [courses, setCourses] = useState([])
  const [editingId, setEditingId] = useState(null)
  const [form, setForm] = useState({ title: '', category: '', description: '' })
  const [selectedCourse, setSelectedCourse] = useState(null)
  const [activeTab, setActiveTab] = useState('content')
  const [learnerProgress, setLearnerProgress] = useState([])
  const [quizAttempts, setQuizAttempts] = useState([])
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadAll = async () => {
    try {
      setError('')
      const [sumRes, coursesRes] = await Promise.all([
        getInstructorDashboard(),
        getMyCourses()
      ])
      setSummary(sumRes.data)
      setCourses(coursesRes.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load instructor data')
    }
  }

  useEffect(() => {
    loadAll()
  }, [])

  const loadCourseInsights = async (courseId) => {
    try {
      const [progRes, quizRes] = await Promise.all([
        getCourseLearnerProgress(courseId),
        getCourseQuizAttempts(courseId)
      ])
      setLearnerProgress(progRes.data)
      setQuizAttempts(quizRes.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load learner insights')
    }
  }

  const handleManageCourse = (course) => {
    setSelectedCourse(course)
    setActiveTab('content')
    loadCourseInsights(course.id)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setMessage('')
    setError('')
    try {
      if (editingId) {
        await updateCourse(editingId, form)
        setMessage('Course updated successfully.')
      } else {
        await createCourse(form)
        setMessage('Course created as DRAFT.')
      }
      setForm({ title: '', category: '', description: '' })
      setEditingId(null)
      loadAll()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save course')
    }
  }

  const handleEdit = (course) => {
    setEditingId(course.id)
    setForm({
      title: course.title,
      category: course.category || '',
      description: course.description || ''
    })
  }

  const handleStatusChange = async (id, status) => {
    try {
      setMessage('')
      setError('')
      await updateCourseStatus(id, status)
      setMessage(`Course status updated to ${status}.`)
      loadAll()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update status')
    }
  }

  const handleDelete = async (id) => {
    try {
      setMessage('')
      setError('')
      await deleteCourse(id)
      if (selectedCourse?.id === id) setSelectedCourse(null)
      setMessage('Course deleted.')
      loadAll()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete course')
    }
  }

  return (
    <div className="container py-4">
      <div className="mb-4">
        <h2 className="mb-1">Instructor Dashboard</h2>
        {summary && (
          <p className="text-muted mb-0">
            Welcome back, <strong>{summary.fullName}</strong> ({summary.email})
          </p>
        )}
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      {summary && (
        <div className="row g-3 mb-4">
          <div className="col-md-4">
            <div className="card p-3 shadow-sm text-center">
              <div className="text-muted small">My Courses</div>
              <div className="fs-3 fw-bold text-primary">{summary.totalCourses}</div>
            </div>
          </div>
          <div className="col-md-4">
            <div className="card p-3 shadow-sm text-center">
              <div className="text-muted small">Published Courses</div>
              <div className="fs-3 fw-bold text-success">{summary.publishedCourses}</div>
            </div>
          </div>
          <div className="col-md-4">
            <div className="card p-3 shadow-sm text-center">
              <div className="text-muted small">Enrolled Learners</div>
              <div className="fs-3 fw-bold text-info">{summary.totalEnrolledLearners}</div>
            </div>
          </div>
        </div>
      )}

      <div className="card shadow-sm p-4 mb-4">
        <h5 className="mb-3">{editingId ? 'Edit Course' : 'Create New Course'}</h5>
        <form onSubmit={handleSubmit}>
          <div className="row g-3">
            <div className="col-md-6">
              <label className="form-label">Course Title</label>
              <input
                type="text"
                className="form-control"
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                required
              />
            </div>
            <div className="col-md-6">
              <label className="form-label">Category</label>
              <input
                type="text"
                className="form-control"
                placeholder="e.g., Java, Web Development"
                value={form.category}
                onChange={(e) => setForm({ ...form, category: e.target.value })}
              />
            </div>
            <div className="col-12">
              <label className="form-label">Description</label>
              <textarea
                className="form-control"
                rows="3"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
              />
            </div>
            <div className="col-12 d-flex gap-2">
              <button type="submit" className="btn btn-primary">
                {editingId ? 'Update Course' : 'Create Course'}
              </button>
              {editingId && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => {
                    setEditingId(null)
                    setForm({ title: '', category: '', description: '' })
                  }}
                >
                  Cancel
                </button>
              )}
            </div>
          </div>
        </form>
      </div>

      <div className="card shadow-sm mb-4">
        <div className="card-header">
          <h5 className="mb-0">My Courses</h5>
        </div>
        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th>Title</th>
                <th>Category</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {courses.map((c) => (
                <tr key={c.id}>
                  <td>{c.title}</td>
                  <td>{c.category || '-'}</td>
                  <td>
                    <span
                      className={`badge ${
                        c.status === 'PUBLISHED'
                          ? 'bg-success'
                          : c.status === 'ARCHIVED'
                          ? 'bg-secondary'
                          : 'bg-warning text-dark'
                      }`}
                    >
                      {c.status}
                    </span>
                  </td>
                  <td className="d-flex flex-wrap gap-1">
                    <button
                      className="btn btn-sm btn-primary"
                      onClick={() => handleManageCourse(c)}
                    >
                      Manage
                    </button>
                    <button
                      className="btn btn-sm btn-outline-primary"
                      onClick={() => handleEdit(c)}
                    >
                      Edit
                    </button>
                    {c.status !== 'PUBLISHED' && (
                      <button
                        className="btn btn-sm btn-outline-success"
                        onClick={() => handleStatusChange(c.id, 'PUBLISHED')}
                      >
                        Publish
                      </button>
                    )}
                    {c.status !== 'ARCHIVED' && (
                      <button
                        className="btn btn-sm btn-outline-secondary"
                        onClick={() => handleStatusChange(c.id, 'ARCHIVED')}
                      >
                        Archive
                      </button>
                    )}
                    <button
                      className="btn btn-sm btn-outline-danger"
                      onClick={() => handleDelete(c.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
              {courses.length === 0 && (
                <tr>
                  <td colSpan="4" className="text-center text-muted py-3">
                    No courses created yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {selectedCourse && (
        <div className="mt-4">
          <div className="d-flex flex-wrap justify-content-between align-items-center mb-2 gap-2">
            <h4>Managing: {selectedCourse.title}</h4>
            <div className="btn-group">
              <button
                className={`btn btn-sm ${activeTab === 'content' ? 'btn-primary' : 'btn-outline-primary'}`}
                onClick={() => setActiveTab('content')}
              >
                Modules & Lessons
              </button>
              <button
                className={`btn btn-sm ${activeTab === 'quiz' ? 'btn-primary' : 'btn-outline-primary'}`}
                onClick={() => setActiveTab('quiz')}
              >
                MCQ Quiz
              </button>
              <button
                className={`btn btn-sm ${activeTab === 'learners' ? 'btn-primary' : 'btn-outline-primary'}`}
                onClick={() => {
                  setActiveTab('learners')
                  loadCourseInsights(selectedCourse.id)
                }}
              >
                Learner Progress & Results
              </button>
            </div>
          </div>

          {activeTab === 'content' && <CourseContentManager course={selectedCourse} />}
          {activeTab === 'quiz' && <QuizBuilder course={selectedCourse} />}
          {activeTab === 'learners' && (
            <div className="mt-3">
              <div className="card shadow-sm mb-4">
                <div className="card-header">
                  <h5 className="mb-0">Enrolled Learner Progress</h5>
                </div>
                <div className="table-responsive">
                  <table className="table table-hover align-middle mb-0">
                    <thead className="table-light">
                      <tr>
                        <th>Learner</th>
                        <th>Email</th>
                        <th>Completed Lessons</th>
                        <th>Completion %</th>
                      </tr>
                    </thead>
                    <tbody>
                      {learnerProgress.map((lp) => (
                        <tr key={lp.learnerId}>
                          <td>{lp.learnerName}</td>
                          <td>{lp.learnerEmail}</td>
                          <td>{lp.completedLessons} / {lp.totalLessons}</td>
                          <td>{lp.completionPercentage}%</td>
                        </tr>
                      ))}
                      {learnerProgress.length === 0 && (
                        <tr>
                          <td colSpan="4" className="text-center text-muted py-3">
                            No learners enrolled yet.
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
              <QuizHistoryTable attempts={quizAttempts} showLearner={true} />
            </div>
          )}
        </div>
      )}
    </div>
  )
}

export default InstructorDashboard
