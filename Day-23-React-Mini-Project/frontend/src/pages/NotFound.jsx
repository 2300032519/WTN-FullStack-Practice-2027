import { Link } from 'react-router-dom'

function NotFound() {
  return (
    <section className="card">
      <h1>404 - Page not found</h1>
      <Link to="/">Go to the dashboard</Link>
    </section>
  )
}

export default NotFound
