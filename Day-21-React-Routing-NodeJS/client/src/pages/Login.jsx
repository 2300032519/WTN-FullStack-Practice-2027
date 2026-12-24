import { useState } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/useAuth'

function Login() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  // where the user wanted to go before being sent to the login page
  const from = location.state?.from || '/dashboard'

  if (user) {
    return <Navigate to={from} replace />
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    if (login(username.trim(), password)) {
      navigate(from, { replace: true })
    } else {
      setError('Invalid username or password')
    }
  }

  return (
    <section className="card">
      <h1>Login</h1>
      {location.state?.from && <p className="muted">Please log in to open {location.state.from}.</p>}
      <form className="login-form" onSubmit={handleSubmit}>
        <label>
          Username
          <input value={username} onChange={(event) => setUsername(event.target.value)} autoComplete="username" />
        </label>
        <label>
          Password
          <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" />
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit">Login</button>
      </form>
      <p className="muted spaced">Demo accounts: admin / admin123 or student / student123</p>
    </section>
  )
}

export default Login
