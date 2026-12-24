import { Link } from 'react-router-dom'
import { students } from '../../data/data'
import { averageMarks } from '../../utils/marks'

// Index child route of "/students"
function StudentList() {
  return (
    <table className="data">
      <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Department</th>
          <th>Average marks</th>
        </tr>
      </thead>
      <tbody>
        {students.map((s) => (
          <tr key={s.id}>
            <td>{s.id}</td>
            <td>
              {/* Exercise 2: the id is part of the address: /students/4 */}
              <Link to={`/students/${s.id}`}>{s.name}</Link>
            </td>
            <td>{s.department}</td>
            <td>{averageMarks(s)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

export default StudentList
