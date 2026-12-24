import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

// Exercise 5: a route guard. Logged in -> show the page; not logged in -> redirect to /login.
// The page the user wanted is passed in "state", so the login page can send them back to it afterwards.
function ProtectedRoute({ children }) {
  const { user } = useAuth()
  const location = useLocation()

  if (!user) {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }
  return children
}

export default ProtectedRoute
