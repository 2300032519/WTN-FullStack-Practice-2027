import { useOutletContext } from 'react-router-dom'

function StudentProfile() {
  const student = useOutletContext()

  return (
    <dl className="profile">
      <dt>Student ID</dt>
      <dd>{student.id}</dd>
      <dt>Email</dt>
      <dd>{student.email}</dd>
      <dt>Department</dt>
      <dd>{student.department}</dd>
      <dt>Courses taken</dt>
      <dd>{student.subjects.length}</dd>
    </dl>
  )
}

export default StudentProfile
