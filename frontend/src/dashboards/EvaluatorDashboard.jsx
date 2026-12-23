import React, { useEffect, useState } from 'react'
import { getAssessmentResults, getCourseAssessments } from '../services/evaluatorService'
import QuizHistoryTable from '../components/QuizHistoryTable'

function EvaluatorDashboard() {
  const [courseSummaries, setCourseSummaries] = useState([])
  const [results, setResults] = useState([])
  const [selectedCourseId, setSelectedCourseId] = useState('')
  const [error, setError] = useState('')

  const loadData = async (courseId = selectedCourseId) => {
    try {
      setError('')
      const [summaryRes, resultsRes] = await Promise.all([
        getCourseAssessments(),
        getAssessmentResults(courseId)
      ])
      setCourseSummaries(summaryRes.data)
      setResults(resultsRes.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load evaluator data')
    }
  }

  useEffect(() => {
    loadData('')
  }, [])

  const handleCourseFilter = (e) => {
    const val = e.target.value
    setSelectedCourseId(val)
    loadData(val)
  }

  const totalAttempts = results.length
  const avgPercentage = totalAttempts === 0
    ? 0
    : Math.round((results.reduce((sum, r) => sum + r.percentage, 0) / totalAttempts) * 100) / 100
  const passCount = results.filter((r) => r.percentage >= 60).length
  const passRate = totalAttempts === 0
    ? 0
    : Math.round((passCount * 100 / totalAttempts) * 100) / 100

  return (
    <div className="container py-4">
      <h2 className="mb-4">Evaluator Dashboard</h2>
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-3 mb-4">
        <div className="col-md-4">
          <div className="card p-3 shadow-sm text-center">
            <div className="text-muted small">Total Quiz Attempts</div>
            <div className="fs-3 fw-bold text-primary">{totalAttempts}</div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card p-3 shadow-sm text-center">
            <div className="text-muted small">Average Score</div>
            <div className="fs-3 fw-bold text-info">{avgPercentage}%</div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card p-3 shadow-sm text-center">
            <div className="text-muted small">Pass Rate (&ge; 60%)</div>
            <div className="fs-3 fw-bold text-success">{passRate}%</div>
          </div>
        </div>
      </div>

      <div className="card shadow-sm mb-4">
        <div className="card-header">
          <h5 className="mb-0">Course Assessment Overview</h5>
        </div>
        <div className="table-responsive">
          <table className="table table-hover align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th>Course</th>
                <th>Instructor</th>
                <th>Questions</th>
                <th>Attempts</th>
                <th>Average Score</th>
              </tr>
            </thead>
            <tbody>
              {courseSummaries.map((c) => (
                <tr key={c.courseId}>
                  <td>{c.courseTitle}</td>
                  <td>{c.instructorName}</td>
                  <td>{c.totalQuestions}</td>
                  <td>{c.totalAttempts}</td>
                  <td>{c.averagePercentage}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="d-flex justify-content-end mb-2">
        <select
          className="form-select w-auto"
          value={selectedCourseId}
          onChange={handleCourseFilter}
        >
          <option value="">All Courses</option>
          {courseSummaries.map((c) => (
            <option key={c.courseId} value={c.courseId}>{c.courseTitle}</option>
          ))}
        </select>
      </div>

      <QuizHistoryTable attempts={results} showLearner={true} />
    </div>
  )
}

export default EvaluatorDashboard
