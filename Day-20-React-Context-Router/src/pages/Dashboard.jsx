import { students } from '../data/data'
import { useAuth } from '../context/useAuth'
import { averageMarks } from '../utils/marks'

// Only reachable when logged in (see ProtectedRoute in App.jsx).
function Dashboard() {
  const { user } = useAuth()

  const ranked = students.map((s) => ({ ...s, average: averageMarks(s) })).sort((a, b) => b.average - a.average)
  const overall = ranked.reduce((sum, s) => sum + s.average, 0) / ranked.length
  const distinction = ranked.filter((s) => s.average >= 85).length

  return (
    <section>
      <h1>Student Dashboard</h1>
      <p className="muted">
        Logged in as {user.name} ({user.role})
      </p>

      <div className="stats">
        <div className="card">
          <p className="muted">Total students</p>
          <p className="value">{students.length}</p>
        </div>
        <div className="card">
          <p className="muted">Average marks</p>
          <p className="value">{overall.toFixed(2)}</p>
        </div>
        <div className="card">
          <p className="muted">Top student</p>
          <p className="value">{ranked[0].name}</p>
        </div>
        <div className="card">
          <p className="muted">Average 85 or more</p>
          <p className="value">{distinction}</p>
        </div>
      </div>

      <table className="data">
        <thead>
          <tr>
            <th>Rank</th>
            <th>Name</th>
            <th>Department</th>
            <th>Average</th>
          </tr>
        </thead>
        <tbody>
          {ranked.map((s, index) => (
            <tr key={s.id}>
              <td>{index + 1}</td>
              <td>{s.name}</td>
              <td>{s.department}</td>
              <td>{s.average}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}

export default Dashboard
