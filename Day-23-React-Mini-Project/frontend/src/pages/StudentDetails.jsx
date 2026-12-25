import { useCallback } from 'react'
import { Link, useParams } from 'react-router-dom'
import { studentApi } from '../api/studentApi'
import { useFetch } from '../hooks/useFetch'
import Loading from '../components/Loading'
import ErrorMessage from '../components/ErrorMessage'

// One page, three different microservices:
//   the student                      -> Student Service
//   the marks report                 -> Marks Service (which itself calls the Student and Course services)
//   the courses of the department    -> Student Service -> Course Service (protected by the circuit breaker)
// Each part has its own loading and error state, so one failing service does not blank the whole page.
function StudentDetails() {
  const { id } = useParams()

  const loadStudent = useCallback(() => studentApi.getById(id), [id])
  const loadReport = useCallback(() => studentApi.getReport(id), [id])
  const loadCourses = useCallback(() => studentApi.getCourses(id), [id])
  const student = useFetch(loadStudent)
  const report = useFetch(loadReport)
  const courses = useFetch(loadCourses)

  if (student.loading) return <Loading text="Loading student..." />
  if (student.error) {
    return (
      <section>
        <ErrorMessage error={student.error} onRetry={student.error.status === 0 ? student.reload : undefined} />
        <Link to="/students">Back to the students</Link>
      </section>
    )
  }

  const s = student.data
  return (
    <section>
      <p>
        <Link to="/students">&larr; All students</Link>
      </p>
      <h1>{s.studentName}</h1>
      <div className="card">
        <p>Student ID: {s.studentId}</p>
        <p>Email: {s.email}</p>
        <p>Department: {s.departmentName}</p>
      </div>

      <h2 className="spaced">Marks report</h2>
      {report.loading && <Loading text="Loading marks..." />}
      {report.error && <ErrorMessage error={report.error} onRetry={report.reload} />}
      {report.data &&
        (report.data.subjects.length === 0 ? (
          <p className="muted">No marks have been recorded for this student yet.</p>
        ) : (
          <>
            <table className="data">
              <thead>
                <tr>
                  <th>Course</th>
                  <th>Marks</th>
                  <th>Grade</th>
                </tr>
              </thead>
              <tbody>
                {report.data.subjects.map((subject) => (
                  <tr key={subject.courseId}>
                    <td>{subject.courseName}</td>
                    <td>{subject.marks}</td>
                    <td>{subject.grade}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            <p>
              Average: <strong data-testid="average">{report.data.average}</strong> - overall grade{' '}
              <strong data-testid="overall-grade">{report.data.overallGrade}</strong>
            </p>
          </>
        ))}

      <h2 className="spaced">Courses offered by the department</h2>
      {courses.loading && <Loading text="Loading courses..." />}
      {courses.error && <ErrorMessage error={courses.error} onRetry={courses.reload} />}
      {courses.data && !courses.data.courseServiceAvailable && (
        // the answer of the circuit breaker fallback (Day 11): the page still works, with a clear warning
        <div className="alert alert-warning" role="status">
          {courses.data.message}
        </div>
      )}
      {courses.data && courses.data.courseServiceAvailable && (
        <ul>
          {courses.data.courses.map((c) => (
            <li key={c.courseId}>
              {c.courseName} ({c.credits} credits)
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

export default StudentDetails
