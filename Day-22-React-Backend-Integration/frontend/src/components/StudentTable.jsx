import { useState } from 'react'

// Student List with the Update and Delete buttons. Delete asks for a confirmation first.
function StudentTable({ students, onEdit, onDelete, linkTo }) {
  const [confirmingId, setConfirmingId] = useState(null)

  if (students.length === 0) {
    return <p className="muted">No students found.</p>
  }

  return (
    <table className="data">
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Email</th>
          <th>Department</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        {students.map((s) => (
          <tr key={s.studentId}>
            <td>{s.studentId}</td>
            <td>{linkTo ? linkTo(s) : s.studentName}</td>
            <td>{s.email}</td>
            <td>{s.departmentName}</td>
            <td>
              {confirmingId === s.studentId ? (
                <span className="row">
                  Delete {s.studentName}?
                  <button
                    className="danger"
                    onClick={() => {
                      setConfirmingId(null)
                      onDelete(s)
                    }}
                  >
                    Confirm
                  </button>
                  <button className="secondary" onClick={() => setConfirmingId(null)}>
                    Cancel
                  </button>
                </span>
              ) : (
                <span className="row">
                  <button className="secondary" onClick={() => onEdit(s)} aria-label={`Edit ${s.studentName}`}>
                    Edit
                  </button>
                  <button className="danger" onClick={() => setConfirmingId(s.studentId)} aria-label={`Delete ${s.studentName}`}>
                    Delete
                  </button>
                </span>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

export default StudentTable
