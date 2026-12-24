import { Link } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

function Home() {
  const { user } = useAuth()

  return (
    <section className="card">
      <h1>Student Management System</h1>
      <p>{user ? `Welcome back, ${user.name}.` : 'Welcome! Log in to open the Student Dashboard.'}</p>
      <div className="row">
        <Link to="/students">View students</Link>
        <Link to="/courses">View courses</Link>
        <Link to="/dashboard">Student dashboard</Link>
      </div>
    </section>
  )
}

export default Home
