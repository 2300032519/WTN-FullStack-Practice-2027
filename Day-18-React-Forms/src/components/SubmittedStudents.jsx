// Exercise 5: display the submitted student details.
function SubmittedStudents({ students }) {
  if (students.length === 0) {
    return <p className="muted">No student registered yet. Submit the form to see the details here.</p>
  }

  return (
    <table className="registrations">
      <thead>
        <tr>
          <th>#</th>
          <th>Name</th>
          <th>Roll number</th>
          <th>Email</th>
          <th>Department</th>
          <th>Gender</th>
          <th>Form used</th>
        </tr>
      </thead>
      <tbody>
        {students.map((s) => (
          <tr key={s.id}>
            <td>{s.id}</td>
            <td>{s.studentName}</td>
            <td>{s.rollNumber}</td>
            <td>{s.email}</td>
            <td>{s.department}</td>
            <td>{s.gender}</td>
            <td>{s.source}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

export default SubmittedStudents
