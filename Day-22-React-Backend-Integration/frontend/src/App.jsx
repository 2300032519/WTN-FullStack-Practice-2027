import { useCallback, useState } from 'react'
import { studentApi } from './api/studentApi'
import { departmentApi } from './api/departmentApi'
import { useFetch } from './hooks/useFetch'
import Loading from './components/Loading'
import ErrorMessage from './components/ErrorMessage'
import Notice from './components/Notice'
import SearchBar from './components/SearchBar'
import StudentForm from './components/StudentForm'
import StudentTable from './components/StudentTable'
import './App.css'

function App() {
  const [query, setQuery] = useState('') // the text of the last search ('' = no search)
  const [editing, setEditing] = useState(null) // the student being updated, or null when registering
  const [formVersion, setFormVersion] = useState(0) // changed after a successful save: gives the form a fresh start
  const [saving, setSaving] = useState(false)
  const [saveError, setSaveError] = useState(null)
  const [notice, setNotice] = useState('')
  const [actionError, setActionError] = useState(null)

  // Exercise 1: load the data from the backend. The list is loaded again whenever "query" changes.
  const loadStudents = useCallback(() => (query ? studentApi.search(query) : studentApi.getAll()), [query])
  const students = useFetch(loadStudents)
  const departments = useFetch(departmentApi.getAll)

  // Exercise 2: Student Registration (POST) and Student Update (PUT)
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
      setSaveError(error) // 400: field errors under the fields; 404 / 409: a message in the form
    } finally {
      setSaving(false)
    }
  }

  // Exercise 2: Student Delete (DELETE)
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

  const startEditing = (student) => {
    setEditing(student)
    setSaveError(null)
    setNotice('')
  }

  return (
    <div className="app">
      <h1>Student Management</h1>
      <p className="muted">React front end talking to the Spring Boot microservices through the API Gateway.</p>

      <Notice message={notice} onClose={() => setNotice('')} />

      <div className="layout-2">
        <div>
          {/* Exercise 3: the departments are needed for the select box; show their own loading / error state */}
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
          <h2>Students</h2>
          <SearchBar
            onSearch={(text) => {
              setNotice('')
              setQuery(text)
            }}
            onClear={() => setQuery('')}
          />
          {query && <p className="muted">Results for "{query}"</p>}

          {/* Exercise 3: the three states of every request: loading, error, data */}
          {students.loading && <Loading text="Loading students..." />}
          {students.error && <ErrorMessage error={students.error} onRetry={students.reload} />}
          {actionError && <ErrorMessage error={actionError} />}
          {students.data && !students.loading && <StudentTable students={students.data} onEdit={startEditing} onDelete={handleDelete} />}
        </section>
      </div>
    </div>
  )
}

export default App
