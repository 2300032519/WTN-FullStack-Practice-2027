import { NavLink, Outlet } from 'react-router-dom'
import { BASE_URL } from '../api/client'

function Layout() {
  return (
    <>
      <header className="navbar">
        <span className="brand">Student Management</span>
        <nav aria-label="Main navigation">
          <NavLink to="/" end>Dashboard</NavLink>
          <NavLink to="/students">Students</NavLink>
          <NavLink to="/courses">Courses</NavLink>
          <NavLink to="/marks">Marks</NavLink>
        </nav>
      </header>
      <main>
        <Outlet />
      </main>
      <footer className="footer">React + Spring Boot microservices, API: {BASE_URL}</footer>
    </>
  )
}

export default Layout
