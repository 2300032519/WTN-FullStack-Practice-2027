import { useCallback, useState } from 'react'
import { Link } from 'react-router-dom'
import { studentApi } from '../api/studentApi'
import { departmentApi } from '../api/departmentApi'
import { useFetch } from '../hooks/useFetch'
import Loading from '../components/Loading'
import ErrorMessage from '../components/ErrorMessage'
import Notice from '../components/Notice'
import SearchBar from '../components/SearchBar'
import StudentForm from '../components/StudentForm'
import StudentTable from '../components/StudentTable'

// Registration, list, update, delete and search of students (the screen of Day 22).
function Students() {
  const [query, setQuery] = useState('')
  const [editing, setEditing] = useState(null)
  const [formVersion, setFormVersion] = useState(0)
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState(null)
  const [notice, setNotice] = useState('')
  const [actionError, setActionError] = useState(null)

  const loadStudents = useCallback(() => (query ? studentApi.search(query) : studentApi.getAll()), [query])
  const students = useFetch(loadStudents)
  const departments = useFetch(departmentApi.getAll)

  const handleSave = async (values) => {
    setSaving(true)
    setSaveError(null)
    try {
      if (editing) {
        await studentApi.update(editing.studentId, values)
        setNotice(`Student ${values.studentName} was updated.`)
      } else {
        await studentApi.create(values)
        setNotice(`Student ${values.studentName} was registered.`)
      }
      setEditing(null)
      setFormVersion((v) => v + 1)
      students.reload()
    } catch (error) {
      setSaveError(error)
    } finally {
      setSaving(false)
    }
  }

  const handleDelete = async (student) => {
    setActionError(null)
    try {
      await studentApi.remove(student.studentId)
      setNotice(`Student ${student.studentName} was deleted.`)
      if (editing?.studentId === student.studentId) setEditing(null)
      students.reload()
    } catch (error) {
      setActionError(error)
    }
  }

  return (
    <div>
      <h1>Students</h1>
      <Notice message={notice} onClose={() => setNotice('')} />

      <div className="layout-2">
        <div>
          {departments.loading && <Loading text="Loading departments..." />}
          {departments.error && <ErrorMessage error={departments.error} onRetry={departments.reload} />}
          {departments.data && (
            <StudentForm
              key={`${editing?.studentId ?? 'new'}-${formVersion}`}
              departments={departments.data}
              editing={editing}
              saving={saving}
              serverError={saveError}
              onSubmit={handleSave}
              onCancel={() => {
                setEditing(null)
                setSaveError(null)
              }}
            />
          )}
        </div>

        <section>
          <SearchBar
            onSearch={(text) => {
              setNotice('')
              setQuery(text)
            }}
            onClear={() => setQuery('')}
          />
          {query && <p className="muted">Results for "{query}"</p>}
          {students.loading && <Loading text="Loading students..." />}
          {students.error && <ErrorMessage error={students.error} onRetry={students.reload} />}
          {actionError && <ErrorMessage error={actionError} />}
          {students.data && !students.loading && (
            <StudentTable
              students={students.data}
              onEdit={(s) => {
                setEditing(s)
                setSaveError(null)
                setNotice('')
              }}
              onDelete={handleDelete}
              linkTo={(s) => <Link to={`/students/${s.studentId}`}>{s.studentName}</Link>}
            />
          )}
        </section>
      </div>
    </div>
  )
}

export default Students
