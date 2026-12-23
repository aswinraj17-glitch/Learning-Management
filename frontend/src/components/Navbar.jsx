import React from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getDashboardPathByRole, getStoredUser, logoutUser } from '../services/authService'

function Navbar() {
  const navigate = useNavigate()
  const user = getStoredUser()

  const handleLogout = () => {
    logoutUser()
    navigate('/login')
  }

  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark">
      <div className="container">
        <Link className="navbar-brand fw-bold" to={user ? getDashboardPathByRole(user.role) : '/login'}>
          LMS Platform
        </Link>

        <div className="d-flex align-items-center gap-3">
          {user ? (
            <>
              <span className="text-light small">
                {user.fullName} ({user.role.replace('ROLE_', '')})
              </span>
              <button className="btn btn-sm btn-outline-light" onClick={handleLogout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <Link className="btn btn-sm btn-outline-light" to="/login">Login</Link>
              <Link className="btn btn-sm btn-primary" to="/register">Register</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  )
}

export default Navbar
