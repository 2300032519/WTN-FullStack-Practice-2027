import { Link, NavLink, Outlet, useNavigate, useParams } from 'react-router-dom'
import { students } from '../../data/data'

// Exercise 2: DYNAMIC ROUTING. The route is "students/:id"; useParams() returns { id: '4' } (always a string).
// Exercise 3: NAVIGATION: Link / NavLink for links, useNavigate() for navigation from code.
function StudentDetails() {
  const { id } = useParams()
  const navigate = useNavigate()

  const index = students.findIndex((s) => String(s.id) === id)
  const student = students[index]

  if (!student) {
    return (
      <div className="card">
        <h2>Student not found</h2>
        <p>There is no student with the id "{id}".</p>
        <Link to="/students">Back to the student list</Link>
      </div>
    )
  }

  const previous = students[index - 1]
  const next = students[index + 1]

  return (
    <div className="card">
      <h2>{student.name}</h2>

      {/* the tabs are nested routes of this route */}
      <nav className="subnav" aria-label="Student sections">
        <NavLink to={`/students/${student.id}`} end>Profile</NavLink>
        <NavLink to={`/students/${student.id}/marks`}>Marks</NavLink>
      </nav>

      {/* the child route (Profile or Marks) is displayed here; the student is handed down through the outlet context */}
      <Outlet context={student} />

      <div className="row spaced">
        <button className="secondary" onClick={() => navigate(-1)}>Go back</button>
        <button className="secondary" onClick={() => navigate('/students')}>All students</button>
        <button disabled={!previous} onClick={() => navigate(`/students/${previous.id}`)}>Previous student</button>
        <button disabled={!next} onClick={() => navigate(`/students/${next.id}`)}>Next student</button>
      </div>
    </div>
  )
}

export default StudentDetails
