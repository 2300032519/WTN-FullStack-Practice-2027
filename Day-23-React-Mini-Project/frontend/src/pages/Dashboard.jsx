import { studentApi } from '../api/studentApi'
import { courseApi } from '../api/courseApi'
import { marksApi } from '../api/marksApi'
import { useFetch } from '../hooks/useFetch'
import Loading from '../components/Loading'
import ErrorMessage from '../components/ErrorMessage'

const GRADES = ['A+', 'A', 'B', 'C', 'D', 'F']

// A bar chart made of plain HTML: the width of each bar is its share of the biggest value.
function BarList({ items, label }) {
  const max = Math.max(1, ...items.map((i) => i.value))
  return (
    <ul className="bars" aria-label={label}>
      {items.map((i) => (
        <li key={i.name}>
          <span>{i.name}</span>
          <span className="bar" style={{ width: `${(i.value / max) * 100}%` }} />
          <strong>{i.value}</strong>
        </li>
      ))}
    </ul>
  )
}

// The dashboard combines three services: students, courses and marks.
function Dashboard() {
  const students = useFetch(studentApi.getAll)
  const courses = useFetch(courseApi.getAll)
  const marks = useFetch(marksApi.getAll)

  const failed = students.error || courses.error || marks.error
  const loading = students.loading || courses.loading || marks.loading

  if (failed) {
    return (
      <section>
        <h1>Dashboard</h1>
        <ErrorMessage
          error={failed}
          onRetry={() => {
            if (students.error) students.reload()
            if (courses.error) courses.reload()
            if (marks.error) marks.reload()
          }}
        />
      </section>
    )
  }
  if (loading || !students.data || !courses.data || !marks.data) {
    return <Loading text="Loading dashboard..." />
  }

  // ----- calculations on the data that came from the API -----
  const overall = marks.data.length ? marks.data.reduce((sum, m) => sum + m.marks, 0) / marks.data.length : 0

  const gradeCounts = GRADES.map((g) => ({ name: g, value: marks.data.filter((m) => m.grade === g).length }))

  const departmentNames = [...new Set(students.data.map((s) => s.departmentName))]
  const perDepartment = departmentNames.map((d) => ({ name: d, value: students.data.filter((s) => s.departmentName === d).length }))

  const averages = students.data
    .map((s) => {
      const own = marks.data.filter((m) => m.studentId === s.studentId)
      return { name: s.studentName, average: own.length ? own.reduce((sum, m) => sum + m.marks, 0) / own.length : null }
    })
    .filter((s) => s.average !== null)
    .sort((a, b) => b.average - a.average)
  const top = averages.slice(0, 3)

  return (
    <section>
      <h1>Dashboard</h1>

      <div className="stats">
        <div className="card">
          <p className="muted">Students</p>
          <p className="value" data-testid="stat-students">{students.data.length}</p>
        </div>
        <div className="card">
          <p className="muted">Courses</p>
          <p className="value" data-testid="stat-courses">{courses.data.length}</p>
        </div>
        <div className="card">
          <p className="muted">Marks entries</p>
          <p className="value" data-testid="stat-marks">{marks.data.length}</p>
        </div>
        <div className="card">
          <p className="muted">Average marks</p>
          <p className="value" data-testid="stat-average">{overall.toFixed(2)}</p>
        </div>
      </div>

      <div className="two-columns">
        <div className="card">
          <h2>Grade distribution</h2>
          <BarList items={gradeCounts} label="Grade distribution" />
        </div>
        <div className="card">
          <h2>Students per department</h2>
          <BarList items={perDepartment} label="Students per department" />
        </div>
      </div>

      <div className="card">
        <h2>Top students (average marks)</h2>
        {top.length === 0 ? (
          <p className="muted">No marks yet.</p>
        ) : (
          <ol aria-label="Top students">
            {top.map((s) => (
              <li key={s.name}>
                {s.name} - {s.average.toFixed(2)}
              </li>
            ))}
          </ol>
        )}
      </div>
    </section>
  )
}

export default Dashboard
