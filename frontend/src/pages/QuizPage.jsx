import React, { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { getLearnerQuiz, submitQuiz } from '../services/quizService'

function QuizPage() {
  const { courseId } = useParams()
  const [questions, setQuestions] = useState([])
  const [selections, setSelections] = useState({})
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const loadQuiz = async () => {
      try {
        const res = await getLearnerQuiz(courseId)
        setQuestions(res.data)
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to load quiz')
      }
    }
    loadQuiz()
  }, [courseId])

  const handleSelect = (questionId, optionId) => {
    setSelections({ ...selections, [questionId]: optionId })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    const answers = Object.entries(selections).map(([questionId, selectedOptionId]) => ({
      questionId,
      selectedOptionId
    }))

    try {
      const res = await submitQuiz(courseId, answers)
      setResult(res.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to submit quiz')
    }
  }

  return (
    <div className="container py-4">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h3>Course MCQ Quiz</h3>
        <Link to={`/learner/courses/${courseId}`} className="btn btn-outline-secondary">
          Back to Lessons
        </Link>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {result ? (
        <div className="card shadow-sm p-4 text-center">
          <h4 className="text-success mb-2">Quiz Submitted!</h4>
          <p className="fs-4 fw-bold mb-1">
            Score: {result.score} / {result.totalMarks} ({result.percentage}%)
          </p>
          <p className="text-muted mb-3">Course: {result.courseTitle}</p>
          <div>
            <Link to="/learner" className="btn btn-primary">
              Back to Learner Dashboard
            </Link>
          </div>
        </div>
      ) : (
        <form onSubmit={handleSubmit}>
          {questions.map((q, index) => (
            <div key={q.id} className="card shadow-sm p-3 mb-3">
              <div className="fw-bold mb-2">
                Q{index + 1}. {q.questionText}{' '}
                <span className="badge bg-secondary">{q.marks} mark{q.marks > 1 ? 's' : ''}</span>
              </div>
              {q.options.map((opt) => (
                <div key={opt.id} className="form-check">
                  <input
                    className="form-check-input"
                    type="radio"
                    name={`question-${q.id}`}
                    id={`opt-${opt.id}`}
                    checked={selections[q.id] === opt.id}
                    onChange={() => handleSelect(q.id, opt.id)}
                    required
                  />
                  <label className="form-check-label" htmlFor={`opt-${opt.id}`}>
                    {opt.optionText}
                  </label>
                </div>
              ))}
            </div>
          ))}

          {questions.length > 0 ? (
            <button type="submit" className="btn btn-success btn-lg">
              Submit Quiz
            </button>
          ) : (
            <div className="alert alert-info">No quiz questions available for this course yet.</div>
          )}
        </form>
      )}
    </div>
  )
}

export default QuizPage
