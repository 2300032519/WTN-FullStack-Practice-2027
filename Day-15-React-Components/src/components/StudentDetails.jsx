function gradeFor(marks) {
  if (marks >= 90) return 'A+'
  if (marks >= 80) return 'A'
  if (marks >= 70) return 'B'
  if (marks >= 60) return 'C'
  if (marks >= 40) return 'D'
  return 'F'
}

// Shows the full details of ONE student.
function StudentDetails({ student }) {
  return (
    <section className="exercise card details">
      <h2>Student details</h2>
      <table>
        <tbody>
          <tr>
            <th>Student ID</th>
            <td>{student.id}</td>
          </tr>
          <tr>
            <th>Name</th>
            <td>{student.name}</td>
          </tr>
          <tr>
            <th>Email</th>
            <td>{student.email}</td>
          </tr>
          <tr>
            <th>Department</th>
            <td>{student.department}</td>
          </tr>
          <tr>
            <th>Marks</th>
            <td>{student.marks}</td>
          </tr>
          <tr>
            <th>Grade</th>
            <td>{gradeFor(student.marks)}</td>
          </tr>
        </tbody>
      </table>
    </section>
  )
}

export default StudentDetails
