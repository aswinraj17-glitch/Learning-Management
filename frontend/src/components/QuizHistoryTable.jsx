import React from 'react'

function QuizHistoryTable({ attempts, showLearner = false }) {
  return (
    <div className="card shadow-sm">
      <div className="card-header">
        <h5 className="mb-0">Quiz Attempt History</h5>
      </div>
      <div className="table-responsive">
        <table className="table table-hover align-middle mb-0">
          <thead className="table-light">
            <tr>
              <th>#</th>
              {showLearner && <th>Learner</th>}
              <th>Course</th>
              <th>Score</th>
              <th>Percentage</th>
              <th>Attempted At</th>
            </tr>
          </thead>
          <tbody>
            {attempts.map((a, idx) => (
              <tr key={a.attemptId}>
                <td>{idx + 1}</td>
                {showLearner && <td>{a.learnerName}</td>}
                <td>{a.courseTitle}</td>
                <td>{a.score} / {a.totalMarks}</td>
                <td>
                  <span
                    className={`badge ${
                      a.percentage >= 60
                        ? 'bg-success'
                        : a.percentage >= 40
                        ? 'bg-warning text-dark'
                        : 'bg-danger'
                    }`}
                  >
                    {a.percentage}%
                  </span>
                </td>
                <td className="small text-muted">
                  {new Date(a.attemptedAt).toLocaleString()}
                </td>
              </tr>
            ))}
            {attempts.length === 0 && (
              <tr>
                <td colSpan={showLearner ? 6 : 5} className="text-center text-muted py-3">
                  No quiz attempts recorded yet.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  )
}

export default QuizHistoryTable
