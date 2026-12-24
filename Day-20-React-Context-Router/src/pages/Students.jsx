import { students } from '../data/data'
import { averageMarks } from '../utils/marks'

function Students() {
  return (
    <section>
      <h1>Students</h1>
      <table className="data">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Department</th>
            <th>Email</th>
            <th>Average marks</th>
          </tr>
        </thead>
        <tbody>
          {students.map((s) => (
            <tr key={s.id}>
              <td>{s.id}</td>
              <td>{s.name}</td>
              <td>{s.department}</td>
              <td>{s.email}</td>
              <td>{averageMarks(s)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}

export default Students
