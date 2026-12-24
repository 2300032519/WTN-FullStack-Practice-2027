import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth'
import { useTheme } from '../context/useTheme'

// The frame shared by every page: the navigation bar on top, the current page (Outlet) below.
function Layout() {
  const { user, logout } = useAuth()
  const { theme, toggleTheme } = useTheme()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/') // programmatic navigation
  }

  return (
    <>
      <header className="navbar">
        <nav aria-label="Main navigation">
          {/* NavLink adds the class "active" to the link of the current page. "end" = match "/" only exactly. */}
          <NavLink to="/" end>Home</NavLink>
          <NavLink to="/students">Student</NavLink>
          <NavLink to="/courses">Courses</NavLink>
          <NavLink to="/about">About</NavLink>
          <NavLink to="/dashboard">Dashboard</NavLink>
        </nav>
        <div className="actions">
          <button onClick={toggleTheme} aria-label="Toggle theme">
            {theme === 'light' ? 'Dark mode' : 'Light mode'}
          </button>
          {user ? (
            <>
              <span>Hi, {user.name}</span>
              <button onClick={handleLogout}>Logout</button>
            </>
          ) : (
            <NavLink to="/login">Login</NavLink>
          )}
        </div>
      </header>

      <main>
        <Outlet />
      </main>
    </>
  )
}

export default Layout
