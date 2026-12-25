import { useState } from 'react'
import { courseApi } from '../api/courseApi'
import { departmentApi } from '../api/departmentApi'
import { useFetch } from '../hooks/useFetch'
import Loading from '../components/Loading'
import ErrorMessage from '../components/ErrorMessage'
import Notice from '../components/Notice'

function Courses() {
  const courses = useFetch(courseApi.getAll)
  const departments = useFetch(departmentApi.getAll)
  const [values, setValues] = useState({ courseName: '', credits: '3', departmentId: '' })
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState(null)
  const [notice, setNotice] = useState('')

  const handleChange = (event) => {
    const { name, value } = event.target
    setValues((previous) => ({ ...previous, [name]: value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setSaveError(null)
    if (!values.departmentId) {
      setSaveError(new Error('Please select a department'))
      return
    }
    setSaving(true)
    try {
      await courseApi.create({ courseName: values.courseName.trim(), credits: Number(values.credits), departmentId: Number(values.departmentId) })
      setNotice(`Course ${values.courseName.trim()} was added.`)
      setValues({ courseName: '', credits: '3', departmentId: '' })
      courses.reload()
    } catch (error) {
      setSaveError(error)
    } finally {
      setSaving(false)
    }
  }

  const fieldError = (name) => saveError?.fieldErrors?.[name]

  return (
    <div>
      <h1>Courses</h1>
      <Notice message={notice} onClose={() => setNotice('')} />

      {departments.error && <ErrorMessage error={departments.error} onRetry={departments.reload} />}
      {departments.data && (
        <form className="card inline-form" onSubmit={handleSubmit} noValidate aria-label="Add course">
          <div className="field">
            <label htmlFor="courseName">Course name</label>
            <input id="courseName" name="courseName" value={values.courseName} onChange={handleChange} aria-invalid={Boolean(fieldError('courseName'))} />
            {fieldError('courseName') && <span className="field-error">{fieldError('courseName')}</span>}
          </div>
          <div className="field">
            <label htmlFor="credits">Credits</label>
            <input id="credits" name="credits" type="number" min="1" max="10" className="marks-input" value={values.credits} onChange={handleChange} aria-invalid={Boolean(fieldError('credits'))} />
            {fieldError('credits') && <span className="field-error">{fieldError('credits')}</span>}
          </div>
          <div className="field">
            <label htmlFor="departmentId">Department</label>
            <select id="departmentId" name="departmentId" value={values.departmentId} onChange={handleChange}>
              <option value="">-- Select --</option>
              {departments.data.map((d) => (
                <option key={d.departmentId} value={d.departmentId}>
                  {d.name}
                </option>
              ))}
            </select>
          </div>
          <button type="submit" disabled={saving}>
            {saving ? 'Saving...' : 'Add course'}
          </button>
          {saveError && !saveError.fieldErrors && (
            <p className="field-error" role="alert">
              {saveError.message}
            </p>
          )}
        </form>
      )}

      {courses.loading && <Loading text="Loading courses..." />}
      {courses.error && <ErrorMessage error={courses.error} onRetry={courses.reload} />}
      {courses.data && !courses.loading && (
        <table className="data">
          <thead>
            <tr>
              <th>ID</th>
              <th>Course</th>
              <th>Credits</th>
              <th>Department</th>
            </tr>
          </thead>
          <tbody>
            {courses.data.map((c) => (
              <tr key={c.courseId}>
                <td>{c.courseId}</td>
                <td>{c.courseName}</td>
                <td>{c.credits}</td>
                <td>{c.departmentName}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}

export default Courses
