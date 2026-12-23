import React, { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getCourseModules } from '../services/moduleService'
import { completeLesson, getCourseProgress } from '../services/progressService'

function CourseLearningPage() {
  const { courseId } = useParams()
  const [modules, setModules] = useState([])
  const [selectedLesson, setSelectedLesson] = useState(null)
  const [progress, setProgress] = useState(null)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadCourse = async () => {
    try {
      setError('')
      const [modRes, progRes] = await Promise.all([
        getCourseModules(courseId),
        getCourseProgress(courseId)
      ])
      setModules(modRes.data)
      setProgress(progRes.data)

      if (!selectedLesson && modRes.data.length > 0 && modRes.data[0].lessons.length > 0) {
        setSelectedLesson(modRes.data[0].lessons[0])
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load course content')
    }
  }

  useEffect(() => {
    loadCourse()
  }, [courseId])

  const completedSet = new Set(progress?.completedLessonIds || [])

  const handleMarkComplete = async () => {
    if (!selectedLesson) return
    setMessage('')
    setError('')
    try {
      const res = await completeLesson(selectedLesson.id)
      setProgress(res.data)
      setMessage('Lesson marked as completed!')
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to mark lesson complete')
    }
  }

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h3>Course Learning</h3>
        <div className="d-flex gap-2">
          <Link to={`/learner/courses/${courseId}/quiz`} className="btn btn-warning">
            Attend MCQ Quiz
          </Link>
          <Link to="/learner" className="btn btn-outline-secondary">
            Back to Dashboard
          </Link>
        </div>
      </div>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      {progress && (
        <div className="card p-3 shadow-sm mb-4">
          <div className="d-flex justify-content-between small mb-1">
            <span>Course Completion</span>
            <span>
              {progress.completedLessons} / {progress.totalLessons} lessons ({progress.completionPercentage}%)
            </span>
          </div>
          <div className="progress">
            <div
              className="progress-bar bg-success"
              style={{ width: `${progress.completionPercentage}%` }}
            />
          </div>
        </div>
      )}

      <div className="row g-4">
        <div className="col-md-4">
          <div className="card shadow-sm p-3">
            <h5 className="mb-3">Course Outline</h5>
            {modules.map((mod) => (
              <div key={mod.id} className="mb-3">
                <div className="fw-bold small text-uppercase text-muted mb-1">
                  Module {mod.orderIndex}: {mod.title}
                </div>
                <div className="list-group">
                  {mod.lessons.map((lesson) => {
                    const isDone = completedSet.has(lesson.id)
                    const isActive = selectedLesson?.id === lesson.id
                    return (
                      <button
                        key={lesson.id}
                        className={`list-group-item list-group-item-action d-flex justify-content-between align-items-center ${
                          isActive ? 'active' : ''
                        }`}
                        onClick={() => {
                          setSelectedLesson(lesson)
                          setMessage('')
                        }}
                      >
                        <span>{lesson.title}</span>
                        {isDone && <span className="badge bg-success">Done</span>}
                      </button>
                    )
                  })}
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="col-md-8">
          <div className="card shadow-sm p-4">
            {selectedLesson ? (
              <>
                <h4 className="mb-3">{selectedLesson.title}</h4>
                <p style={{ whiteSpace: 'pre-line' }}>
                  {selectedLesson.content || 'No text content provided for this lesson.'}
                </p>
                {selectedLesson.videoUrl && (
                  <p>
                    <strong>Video Resource: </strong>
                    <a href={selectedLesson.videoUrl} target="_blank" rel="noreferrer">
                      Watch Lesson Video
                    </a>
                  </p>
                )}
                <hr />
                <button
                  className={`btn ${
                    completedSet.has(selectedLesson.id) ? 'btn-success' : 'btn-primary'
                  }`}
                  disabled={completedSet.has(selectedLesson.id)}
                  onClick={handleMarkComplete}
                >
                  {completedSet.has(selectedLesson.id) ? 'Completed' : 'Mark as Completed'}
                </button>
              </>
            ) : (
              <p className="text-muted mb-0">Select a lesson to start studying.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}

export default CourseLearningPage
