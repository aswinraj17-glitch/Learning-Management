import React, { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  browsePublishedCourses,
  enrollInCourse,
  getMyEnrollments
} from '../services/learnerService'
import { getAllMyProgress } from '../services/progressService'
import { getMyQuizAttempts } from '../services/quizService'
import QuizHistoryTable from '../components/QuizHistoryTable'

function LearnerDashboard() {
  const [availableCourses, setAvailableCourses] = useState([])
  const [enrollments, setEnrollments] = useState([])
  const [progressMap, setProgressMap] = useState({})
  const [attempts, setAttempts] = useState([])
  const [search, setSearch] = useState('')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadData = async (query = search) => {
    try {
      setError('')
      const [coursesRes, enrollRes, progRes, attemptRes] = await Promise.all([
        browsePublishedCourses(query),
        getMyEnrollments(),
        getAllMyProgress(),
        getMyQuizAttempts()
      ])
      setAvailableCourses(coursesRes.data)
      setEnrollments(enrollRes.data)
      setAttempts(attemptRes.data)

      const map = {}
      progRes.data.forEach((p) => {
        map[p.courseId] = p
      })
      setProgressMap(map)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load learner data')
    }
  }

  useEffect(() => {
    loadData('')
  }, [])

  const enrolledCourseIds = new Set(enrollments.map((e) => e.courseId))

  const handleSearch = (e) => {
    e.preventDefault()
    loadData(search)
  }

  const handleEnroll = async (courseId) => {
    setMessage('')
    setError('')
    try {
      await enrollInCourse(courseId)
      setMessage('Enrolled in course successfully!')
      loadData(search)
    } catch (err) {
      setError(err.response?.data?.message || 'Enrollment failed')
    }
  }

  return (
    <div className="container py-4">
      <h2 className="mb-4">Learner Dashboard</h2>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="mb-5">
        <h4 className="mb-3">My Enrolled Courses & Progress</h4>
        <div className="row g-3">
          {enrollments.map((enr) => {
            const prog = progressMap[enr.courseId]
            const pct = prog ? prog.completionPercentage : 0
            return (
              <div key={enr.id} className="col-md-4">
                <div className="card h-100 shadow-sm p-3 d-flex flex-column justify-content-between">
                  <div>
                    <span className="badge bg-info text-dark mb-2">
                      {enr.courseCategory || 'Course'}
                    </span>
                    <h5 className="card-title">{enr.courseTitle}</h5>
                    <p className="text-muted small mb-2">
                      Instructor: {enr.instructorName}
                    </p>
                    <div className="small text-muted mb-1">
                      Progress: {pct}% ({prog ? `${prog.completedLessons}/${prog.totalLessons}` : '0/0'} lessons)
                    </div>
                    <div className="progress mb-3" style={{ height: '8px' }}>
                      <div className="progress-bar bg-success" style={{ width: `${pct}%` }} />
                    </div>
                  </div>
                  <div className="d-flex gap-2">
                    <Link
                      to={`/learner/courses/${enr.courseId}`}
                      className="btn btn-sm btn-primary flex-grow-1"
                    >
                      Study Lessons
                    </Link>
                    <Link
                      to={`/learner/courses/${enr.courseId}/quiz`}
                      className="btn btn-sm btn-outline-warning"
                    >
                      Quiz
                    </Link>
                  </div>
                </div>
              </div>
            )
          })}
          {enrollments.length === 0 && (
            <div className="col-12">
              <p className="text-muted">You are not enrolled in any courses yet.</p>
            </div>
          )}
        </div>
      </div>

      <div className="mb-5">
        <div className="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
          <h4 className="mb-0">Browse Available Courses</h4>
          <form onSubmit={handleSearch} className="d-flex gap-2">
            <input
              type="text"
              className="form-control"
              placeholder="Search courses..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <button type="submit" className="btn btn-outline-primary">Search</button>
          </form>
        </div>

        <div className="row g-3">
          {availableCourses.map((course) => {
            const isEnrolled = enrolledCourseIds.has(course.id)
            return (
              <div key={course.id} className="col-md-4">
                <div className="card h-100 shadow-sm p-3 d-flex flex-column justify-content-between">
                  <div>
                    <span className="badge bg-secondary mb-2">
                      {course.category || 'General'}
                    </span>
                    <h5 className="card-title">{course.title}</h5>
                    <p className="text-muted small">{course.description}</p>
                  </div>
                  <div>
                    <div className="small text-muted mb-2">
                      By {course.instructorName}
                    </div>
                    <button
                      className={`btn w-100 ${isEnrolled ? 'btn-success' : 'btn-primary'}`}
                      disabled={isEnrolled}
                      onClick={() => handleEnroll(course.id)}
                    >
                      {isEnrolled ? 'Enrolled' : 'Enroll Now'}
                    </button>
                  </div>
                </div>
              </div>
            )
          })}
          {availableCourses.length === 0 && (
            <div className="col-12">
              <p className="text-muted">No published courses found.</p>
            </div>
          )}
        </div>
      </div>

      <QuizHistoryTable attempts={attempts} showLearner={false} />
    </div>
  )
}

export default LearnerDashboard
