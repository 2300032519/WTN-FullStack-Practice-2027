import { useState } from 'react'

// Exercises 2 and 3: ONE form for Student Registration (no "editing" prop) and Student Update (editing = the student).
// The parent gives it key={...}, so when another student is selected the form starts again with that student's values.
function StudentForm({ departments, editing, saving, serverError, onSubmit, onCancel }) {
  const [values, setValues] = useState({
    studentName: editing?.studentName ?? '',
    email: editing?.email ?? '',
    departmentId: editing ? String(editing.departmentId) : '',
  })
  const [localErrors, setLocalErrors] = useState({})

  const handleChange = (event) => {
    const { name, value } = event.target
    setValues((previous) => ({ ...previous, [name]: value }))
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    // quick checks in the browser; the backend validates again (never trust only the front end)
    const errors = {}
    if (!values.studentName.trim()) errors.studentName = 'Student name is required'
    if (!values.email.trim()) errors.email = 'Email is required'
    if (!values.departmentId) errors.departmentId = 'Please select a department'
    setLocalErrors(errors)
    if (Object.keys(errors).length > 0) return

    onSubmit({ studentName: values.studentName.trim(), email: values.email.trim(), departmentId: Number(values.departmentId) })
  }

  // the messages of the backend (400 validation) are shown under the matching field
  const errorFor = (field) => localErrors[field] || serverError?.fieldErrors?.[field]

  return (
    <form className="card student-form" onSubmit={handleSubmit} noValidate aria-label={editing ? 'Update student' : 'Register student'}>
      <h2>{editing ? `Update student #${editing.studentId}` : 'Register a student'}</h2>

      <div className="field">
        <label htmlFor="studentName">Student name</label>
        <input id="studentName" name="studentName" value={values.studentName} onChange={handleChange} aria-invalid={Boolean(errorFor('studentName'))} aria-describedby={errorFor('studentName') ? 'studentName-error' : undefined} />
        {errorFor('studentName') && <span className="field-error" id="studentName-error">{errorFor('studentName')}</span>}
      </div>

      <div className="field">
        <label htmlFor="email">Email</label>
        <input id="email" name="email" type="email" value={values.email} onChange={handleChange} aria-invalid={Boolean(errorFor('email'))} aria-describedby={errorFor('email') ? 'email-error' : undefined} />
        {errorFor('email') && <span className="field-error" id="email-error">{errorFor('email')}</span>}
      </div>

      <div className="field">
        <label htmlFor="departmentId">Department</label>
        <select id="departmentId" name="departmentId" value={values.departmentId} onChange={handleChange} aria-invalid={Boolean(errorFor('departmentId'))} aria-describedby={errorFor('departmentId') ? 'departmentId-error' : undefined}>
          <option value="">-- Select --</option>
          {departments.map((d) => (
            <option key={d.departmentId} value={d.departmentId}>
              {d.name}
            </option>
          ))}
        </select>
        {errorFor('departmentId') && <span className="field-error" id="departmentId-error">{errorFor('departmentId')}</span>}
      </div>

      {/* errors that belong to the whole request (for example "email already exists") */}
      {serverError && !serverError.fieldErrors && (
        <p className="field-error" role="alert">
          {serverError.message}
        </p>
      )}

      <div className="row">
        <button type="submit" disabled={saving}>
          {saving ? 'Saving...' : editing ? 'Save changes' : 'Register'}
        </button>
        {editing && (
          <button type="button" className="secondary" onClick={onCancel}>
            Cancel
          </button>
        )}
      </div>
    </form>
  )
}

export default StudentForm
