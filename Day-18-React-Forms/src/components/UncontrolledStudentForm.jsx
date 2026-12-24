import { useRef, useState } from 'react'
import { DEPARTMENTS, GENDERS, validateStudent } from '../utils/validation'
import { RadioGroupField, SelectField, TextField } from './FormFields'

// Exercise 3: UNCONTROLLED components.
// The browser (the DOM) keeps the values. React does not follow every keystroke:
// it reads the values once, when the form is submitted, using FormData (a ref gives access to the form).
function UncontrolledStudentForm({ onSubmit }) {
  const formRef = useRef(null)
  const [errors, setErrors] = useState({})

  const handleSubmit = (event) => {
    event.preventDefault()
    const values = Object.fromEntries(new FormData(formRef.current)) // { studentName: '...', rollNumber: '...', ... }
    const found = validateStudent(values)
    setErrors(found)
    if (Object.keys(found).length > 0) return

    onSubmit({ ...values, studentName: values.studentName.trim(), email: values.email.trim() })
    formRef.current.reset() // the DOM method clears the fields
    setErrors({})
  }

  return (
    <form ref={formRef} className="student-form card" onSubmit={handleSubmit} noValidate aria-label="Uncontrolled student registration form">
      {/* defaultValue (not value): only the INITIAL value; no onChange handlers are needed */}
      <TextField label="Student Name" name="studentName" defaultValue="" error={errors.studentName} placeholder="Anitha Reddy" />
      <TextField label="Roll Number" name="rollNumber" defaultValue="" error={errors.rollNumber} placeholder="23CS001" />
      <TextField label="Email" name="email" type="email" defaultValue="" error={errors.email} placeholder="anitha@example.com" />
      <SelectField label="Department" name="department" options={DEPARTMENTS} defaultValue="" error={errors.department} />
      <RadioGroupField label="Gender" name="gender" options={GENDERS} error={errors.gender} />

      <div className="row">
        <button type="submit">Register student</button>
        <button type="button" className="secondary" onClick={() => { formRef.current.reset(); setErrors({}) }}>
          Reset
        </button>
      </div>
    </form>
  )
}

export default UncontrolledStudentForm
