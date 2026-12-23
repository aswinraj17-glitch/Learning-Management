import React, { useEffect, useState } from 'react'
import { addQuestion, deleteQuestion, getInstructorQuestions } from '../services/quizService'

function QuizBuilder({ course }) {
  const [questions, setQuestions] = useState([])
  const [questionText, setQuestionText] = useState('')
  const [marks, setMarks] = useState(1)
  const [options, setOptions] = useState([
    { optionText: '', correct: true },
    { optionText: '', correct: false },
    { optionText: '', correct: false },
    { optionText: '', correct: false }
  ])
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadQuestions = async () => {
    try {
      const res = await getInstructorQuestions(course.id)
      setQuestions(res.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load questions')
    }
  }

  useEffect(() => {
    if (course?.id) loadQuestions()
  }, [course?.id])

  const handleCorrectChange = (idx) => {
    setOptions(options.map((opt, i) => ({ ...opt, correct: i === idx })))
  }

  const handleOptionTextChange = (idx, value) => {
    setOptions(options.map((opt, i) => (i === idx ? { ...opt, optionText: value } : opt)))
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setMessage('')
    setError('')
    try {
      await addQuestion(course.id, { questionText, marks, options })
      setQuestionText('')
      setMarks(1)
      setOptions([
        { optionText: '', correct: true },
        { optionText: '', correct: false },
        { optionText: '', correct: false },
        { optionText: '', correct: false }
      ])
      setMessage('MCQ question added!')
      loadQuestions()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add question')
    }
  }

  return (
    <div className="card shadow-sm p-4 mt-4">
      <h5 className="mb-3">MCQ Quiz Builder for: {course.title}</h5>
      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <form onSubmit={handleSubmit} className="mb-4">
        <div className="row g-2 mb-3">
          <div className="col-md-10">
            <label className="form-label">Question</label>
            <input
              type="text"
              className="form-control"
              value={questionText}
              onChange={(e) => setQuestionText(e.target.value)}
              required
            />
          </div>
          <div className="col-md-2">
            <label className="form-label">Marks</label>
            <input
              type="number"
              className="form-control"
              min="1"
              value={marks}
              onChange={(e) => setMarks(Number(e.target.value))}
            />
          </div>
        </div>

        <div className="mb-3">
          <label className="form-label">Options (select the correct answer)</label>
          {options.map((opt, idx) => (
            <div key={idx} className="input-group mb-2">
              <div className="input-group-text">
                <input
                  type="radio"
                  name="correctOption"
                  checked={opt.correct}
                  onChange={() => handleCorrectChange(idx)}
                />
              </div>
              <input
                type="text"
                className="form-control"
                placeholder={`Option ${idx + 1}`}
                value={opt.optionText}
                onChange={(e) => handleOptionTextChange(idx, e.target.value)}
                required
              />
            </div>
          ))}
        </div>

        <button type="submit" className="btn btn-primary">Add MCQ Question</button>
      </form>

      <h6>Existing Questions ({questions.length})</h6>
      <ul className="list-group">
        {questions.map((q, index) => (
          <li key={q.id} className="list-group-item">
            <div className="d-flex justify-content-between align-items-start">
              <div>
                <strong>Q{index + 1}. {q.questionText}</strong> ({q.marks} mark{q.marks > 1 ? 's' : ''})
                <ul className="mt-1 mb-0">
                  {q.options.map((o) => (
                    <li key={o.id} className={o.isCorrect ? 'text-success fw-bold' : ''}>
                      {o.optionText} {o.isCorrect ? '(Correct)' : ''}
                    </li>
                  ))}
                </ul>
              </div>
              <button
                className="btn btn-sm btn-outline-danger"
                onClick={() => deleteQuestion(q.id).then(loadQuestions)}
              >
                Delete
              </button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  )
}

export default QuizBuilder
