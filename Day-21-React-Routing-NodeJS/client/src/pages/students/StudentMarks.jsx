import { useOutletContext } from 'react-router-dom'
import { averageMarks } from '../../utils/marks'

function StudentMarks() {
  const student = useOutletContext()

  return (
    <>
      <table className="data">
        <thead>
          <tr>
            <th>Course</th>
            <th>Marks</th>
          </tr>
        </thead>
        <tbody>
          {student.subjects.map((s) => (
            <tr key={s.course}>
              <td>{s.course}</td>
              <td>{s.marks}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <p>
        Average: <strong>{averageMarks(student)}</strong>
      </p>
    </>
  )
}

export default StudentMarks
