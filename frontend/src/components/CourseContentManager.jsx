import React, { useEffect, useState } from 'react'
import {
  addLesson,
  addModule,
  deleteLesson,
  deleteModule,
  getCourseModules
} from '../services/moduleService'

function CourseContentManager({ course }) {
  const [modules, setModules] = useState([])
  const [moduleForm, setModuleForm] = useState({ title: '', orderIndex: 1 })
  const [lessonForms, setLessonForms] = useState({})
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  const loadModules = async () => {
    try {
      const res = await getCourseModules(course.id)
      setModules(res.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load modules')
    }
  }

  useEffect(() => {
    if (course?.id) loadModules()
  }, [course?.id])

  const handleAddModule = async (e) => {
    e.preventDefault()
    setMessage('')
    setError('')
    try {
      await addModule(course.id, moduleForm)
      setModuleForm({ title: '', orderIndex: modules.length + 2 })
      setMessage('Module added.')
      loadModules()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add module')
    }
  }

  const handleAddLesson = async (e, moduleId) => {
    e.preventDefault()
    setMessage('')
    setError('')
    const lf = lessonForms[moduleId] || { title: '', content: '', videoUrl: '', orderIndex: 1 }
    try {
      await addLesson(moduleId, lf)
      setLessonForms({ ...lessonForms, [moduleId]: { title: '', content: '', videoUrl: '', orderIndex: 1 } })
      setMessage('Lesson added.')
      loadModules()
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add lesson')
    }
  }

  return (
    <div className="card shadow-sm p-4 mt-4">
      <h5 className="mb-3">Modules & Lessons for: {course.title}</h5>
      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <form onSubmit={handleAddModule} className="row g-2 mb-4">
        <div className="col-md-7">
          <input
            type="text"
            className="form-control"
            placeholder="New Module Title"
            value={moduleForm.title}
            onChange={(e) => setModuleForm({ ...moduleForm, title: e.target.value })}
            required
          />
        </div>
        <div className="col-md-2">
          <input
            type="number"
            className="form-control"
            min="1"
            value={moduleForm.orderIndex}
            onChange={(e) => setModuleForm({ ...moduleForm, orderIndex: Number(e.target.value) })}
          />
        </div>
        <div className="col-md-3">
          <button type="submit" className="btn btn-primary w-100">Add Module</button>
        </div>
      </form>

      {modules.map((mod) => {
        const lf = lessonForms[mod.id] || { title: '', content: '', videoUrl: '', orderIndex: 1 }
        return (
          <div key={mod.id} className="border rounded p-3 mb-3">
            <div className="d-flex justify-content-between align-items-center mb-2">
              <h6 className="mb-0">
                Module {mod.orderIndex}: {mod.title}
              </h6>
              <button
                className="btn btn-sm btn-outline-danger"
                onClick={() => deleteModule(mod.id).then(loadModules)}
              >
                Delete Module
              </button>
            </div>

            <ul className="list-group mb-3">
              {mod.lessons.map((l) => (
                <li key={l.id} className="list-group-item d-flex justify-content-between align-items-center">
                  <div>
                    <strong>{l.orderIndex}. {l.title}</strong>
                    {l.content && <div className="small text-muted">{l.content}</div>}
                  </div>
                  <button
                    className="btn btn-sm btn-outline-danger"
                    onClick={() => deleteLesson(l.id).then(loadModules)}
                  >
                    Delete
                  </button>
                </li>
              ))}
              {mod.lessons.length === 0 && (
                <li className="list-group-item text-muted small">No lessons yet.</li>
              )}
            </ul>

            <form onSubmit={(e) => handleAddLesson(e, mod.id)} className="row g-2">
              <div className="col-md-4">
                <input
                  type="text"
                  className="form-control form-control-sm"
                  placeholder="Lesson Title"
                  value={lf.title}
                  onChange={(e) =>
                    setLessonForms({ ...lessonForms, [mod.id]: { ...lf, title: e.target.value } })
                  }
                  required
                />
              </div>
              <div className="col-md-4">
                <input
                  type="text"
                  className="form-control form-control-sm"
                  placeholder="Lesson Content / Summary"
                  value={lf.content}
                  onChange={(e) =>
                    setLessonForms({ ...lessonForms, [mod.id]: { ...lf, content: e.target.value } })
                  }
                />
              </div>
              <div className="col-md-2">
                <input
                  type="text"
                  className="form-control form-control-sm"
                  placeholder="Video URL (optional)"
                  value={lf.videoUrl}
                  onChange={(e) =>
                    setLessonForms({ ...lessonForms, [mod.id]: { ...lf, videoUrl: e.target.value } })
                  }
                />
              </div>
              <div className="col-md-2">
                <button type="submit" className="btn btn-sm btn-success w-100">Add Lesson</button>
              </div>
            </form>
          </div>
        )
      })}
    </div>
  )
}

export default CourseContentManager
