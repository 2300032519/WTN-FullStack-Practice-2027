// A NORMAL component: it knows nothing about logging.
function StudentList({ students }) {
  return (
    <div className="card">
      <h3>Student list</h3>
      <ul>
        {students.map((s) => (
          <li key={s.id}>
            {s.name} ({s.department}) - {s.marks}
          </li>
        ))}
      </ul>
    </div>
  )
}

export default StudentList
