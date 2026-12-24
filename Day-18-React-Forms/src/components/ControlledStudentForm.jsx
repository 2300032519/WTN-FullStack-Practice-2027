import { useState } from 'react'
import { DEPARTMENTS, GENDERS, validateStudent } from '../utils/validation'
import { RadioGroupField, SelectField, TextField } from './FormFields'

const EMPTY = { studentName: '', rollNumber: '', email: '', department: '', gender: '' }

// Exercise 2: CONTROLLED components.
// React state is the single source of truth: every input shows state (value=...) and reports changes (onChange=...).
function ControlledStudentForm({ onSubmit }) {
  const [values, setValues] = useState(EMPTY)
  const [touched, setTouched] = useState({}) // which fields the user has already visited

  // Validation runs on every render, so the error messages follow what the user types.
  const errors = validateStudent(values)
  // An error is only shown after the field was touched (so an empty form does not start red)
  const errorFor = (field) => (touched[field] ? errors[field] : undefined)

  const handleChange = (event) => {
    const { name, value, type } = event.target
    // Only a controlled input can change what the user types: the roll number is forced to capital letters.
    const newValue = name === 'rollNumber' ? value.toUpperCase() : value
    setValues((previous) => ({ ...previous, [name]: newValue }))
    // selects and radio buttons have no "leaving the field" moment worth waiting for
    if (type === 'radio' || type === 'select-one') {
      setTouched((previous) => ({ ...previous, [name]: true }))
    }
  }

  const handleBlur = (event) => {
    const { name } = event.target
    setTouched((previous) => ({ ...previous, [name]: true }))
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    // show every error now
    setTouched({ studentName: true, rollNumber: true, email: true, department: true, gender: true })
    if (Object.keys(errors).length > 0) return

    onSubmit({ ...values, studentName: values.studentName.trim(), email: values.email.trim() })
    setValues(EMPTY)
    setTouched({})
  }

  return (
    <form className="student-form card" onSubmit={handleSubmit} noValidate aria-label="Controlled student registration form">
      <TextField label="Student Name" name="studentName" value={values.studentName} onChange={handleChange} onBlur={handleBlur} error={errorFor('studentName')} placeholder="Anitha Reddy" />
      <TextField label="Roll Number" name="rollNumber" value={values.rollNumber} onChange={handleChange} onBlur={handleBlur} error={errorFor('rollNumber')} placeholder="23CS001" />
      <TextField label="Email" name="email" type="email" value={values.email} onChange={handleChange} onBlur={handleBlur} error={errorFor('email')} placeholder="anitha@example.com" />
      <SelectField label="Department" name="department" options={DEPARTMENTS} value={values.department} onChange={handleChange} error={errorFor('department')} />
      <RadioGroupField label="Gender" name="gender" options={GENDERS} value={values.gender} onChange={handleChange} error={errorFor('gender')} />

      <div className="row">
        <button type="submit">Register student</button>
        <button type="button" className="secondary" onClick={() => { setValues(EMPTY); setTouched({}) }}>
          Reset
        </button>
      </div>
    </form>
  )
}

export default ControlledStudentForm
