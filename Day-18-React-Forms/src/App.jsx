import { useState } from 'react'
import ControlledStudentForm from './components/ControlledStudentForm'
import UncontrolledStudentForm from './components/UncontrolledStudentForm'
import SubmittedStudents from './components/SubmittedStudents'
import './App.css'

function App() {
  const [mode, setMode] = useState('controlled')
  const [students, setStudents] = useState([])

  // Called by either form with valid data
  const handleRegister = (student, source) => {
    setStudents((previous) => [...previous, { ...student, id: previous.length + 1, source }])
  }

  return (
    <div className="app">
      <h1>Student Registration</h1>

      <div className="tabs" role="tablist">
        <button role="tab" aria-selected={mode === 'controlled'} className={mode === 'controlled' ? 'active' : ''} onClick={() => setMode('controlled')}>
          Controlled form
        </button>
        <button role="tab" aria-selected={mode === 'uncontrolled'} className={mode === 'uncontrolled' ? 'active' : ''} onClick={() => setMode('uncontrolled')}>
          Uncontrolled form
        </button>
      </div>

      {mode === 'controlled' ? (
        <>
          <p className="muted hint">State holds every value; errors appear while you type or leave a field; the roll number is converted to capital letters.</p>
          <ControlledStudentForm onSubmit={(s) => handleRegister(s, 'Controlled')} />
        </>
      ) : (
        <>
          <p className="muted hint">The browser holds the values; React reads them when you press Register; errors appear after submit.</p>
          <UncontrolledStudentForm onSubmit={(s) => handleRegister(s, 'Uncontrolled')} />
        </>
      )}

      <section className="exercise">
        <h2>Registered students ({students.length})</h2>
        <SubmittedStudents students={students} />
      </section>
    </div>
  )
}

export default App
