import { useState } from 'react'
import { marksApi } from '../api/marksApi'
import { studentApi } from '../api/studentApi'
import { courseApi } from '../api/courseApi'
import { useFetch } from '../hooks/useFetch'
import Loading from '../components/Loading'
import ErrorMessage from '../components/ErrorMessage'
import Notice from '../components/Notice'

// Enter marks and correct them. The Marks Service stores only ids, so the names come from the other two lists.
function Marks() {
  const marks = useFetch(marksApi.getAll)
  const students = useFetch(studentApi.getAll)
  const courses = useFetch(courseApi.getAll)

  const [values, setValues] = useState({ studentId: '', courseId: '', marks: '' })
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState(null)
  const [notice, setNotice] = useState('')
  const [editingId, setEditingId] = useState(null)
  const [editValue, setEditValue] = useState('')
  const [editError, setEditError] = useState(null)

  const ready = marks.data && students.data && courses.data
  const failed = marks.error || students.error || courses.error
  const nameOfStudent = (id) => students.data?.find((s) => s.studentId === id)?.studentName ?? `Student ${id}`
  const nameOfCourse = (id) => courses.data?.find((c) => c.courseId === id)?.courseName ?? `Course ${id}`

  const handleChange = (event) => {
    const { name, value } = event.target
    setValues((previous) => ({ ...previous, [name]: value }))
  }

  const handleAdd = async (event) => {
    event.preventDefault()
    setSaveError(null)
    if (!values.studentId || !values.courseId || values.marks === '') {
      setSaveError(new Error('Select a student, a course and enter the marks'))
      return
    }
    setSaving(true)
    try {
      await marksApi.add({ studentId: Number(values.studentId), courseId: Number(values.courseId), marks: Number(values.marks) })
      setNotice('Marks were saved.')
      setValues({ studentId: '', courseId: '', marks: '' })
      marks.reload()
    } catch (error) {
      setSaveError(error) // 404 unknown student / course, 409 already recorded, 400 marks outside 0-100
    } finally {
      setSaving(false)
    }
  }

  const handleUpdate = async (entry) => {
    setEditError(null)
    try {
      await marksApi.update(entry.marksId, Number(editValue))
      setNotice('Marks were updated.')
      setEditingId(null)
      marks.reload()
    } catch (error) {
      setEditError(error)
    }
  }

  return (
    <div>
      <h1>Marks</h1>
      <Notice message={notice} onClose={() => setNotice('')} />

      {(marks.loading || students.loading || courses.loading) && !failed && <Loading text="Loading marks..." />}
      {failed && (
        <ErrorMessage
          error={marks.error || students.error || courses.error}
          onRetry={() => {
            if (marks.error) marks.reload()
            if (students.error) students.reload()
            if (courses.error) courses.reload()
          }}
        />
      )}

      {ready && (
        <>
          <form className="card inline-form" onSubmit={handleAdd} noValidate aria-label="Add marks">
            <div className="field">
              <label htmlFor="studentId">Student</label>
              <select id="studentId" name="studentId" value={values.studentId} onChange={handleChange}>
                <option value="">-- Select --</option>
                {students.data.map((s) => (
                  <option key={s.studentId} value={s.studentId}>
                    {s.studentName}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="courseId">Course</label>
              <select id="courseId" name="courseId" value={values.courseId} onChange={handleChange}>
                <option value="">-- Select --</option>
                {courses.data.map((c) => (
                  <option key={c.courseId} value={c.courseId}>
                    {c.courseName}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="marks">Marks (0-100)</label>
              <input id="marks" name="marks" type="number" min="0" max="100" className="marks-input" value={values.marks} onChange={handleChange} />
              {saveError?.fieldErrors?.marks && <span className="field-error">{saveError.fieldErrors.marks}</span>}
            </div>
            <button type="submit" disabled={saving}>
              {saving ? 'Saving...' : 'Save marks'}
            </button>
            {saveError && !saveError.fieldErrors && (
              <p className="field-error" role="alert">
                {saveError.message}
              </p>
            )}
          </form>

          {editError && <ErrorMessage error={editError} />}
          <table className="data">
            <thead>
              <tr>
                <th>Student</th>
                <th>Course</th>
                <th>Marks</th>
                <th>Grade</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {marks.data.map((m) => (
                <tr key={m.marksId}>
                  <td>{nameOfStudent(m.studentId)}</td>
                  <td>{nameOfCourse(m.courseId)}</td>
                  <td>
                    {editingId === m.marksId ? (
                      <input type="number" min="0" max="100" className="marks-input" value={editValue} onChange={(event) => setEditValue(event.target.value)} aria-label="New marks" />
                    ) : (
                      m.marks
                    )}
                  </td>
                  <td>{m.grade}</td>
                  <td>
                    {editingId === m.marksId ? (
                      <span className="row">
                        <button onClick={() => handleUpdate(m)}>Save</button>
                        <button className="secondary" onClick={() => setEditingId(null)}>
                          Cancel
                        </button>
                      </span>
                    ) : (
                      <button
                        className="secondary"
                        aria-label={`Edit marks of ${nameOfStudent(m.studentId)} in ${nameOfCourse(m.courseId)}`}
                        onClick={() => {
                          setEditingId(m.marksId)
                          setEditValue(String(m.marks))
                          setEditError(null)
                        }}
                      >
                        Edit
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </>
      )}
    </div>
  )
}

export default Marks
