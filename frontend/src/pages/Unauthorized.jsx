import React from 'react'
import { Link } from 'react-router-dom'

function Unauthorized() {
  return (
    <div className="container py-5">
      <div className="card border-danger shadow-sm p-4 text-center">
        <h2 className="text-danger mb-2">403 - Access Denied</h2>
        <p className="text-muted mb-3">
          You do not have permission to view this page.
        </p>
        <div>
          <Link to="/login" className="btn btn-primary">
            Back to Login
          </Link>
        </div>
      </div>
    </div>
  )
}

export default Unauthorized
