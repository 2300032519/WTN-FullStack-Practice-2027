import { Link } from 'react-router-dom'

function NotFound() {
  return (
    <section className="card">
      <h1>404 - Page not found</h1>
      <p>The address you typed does not exist in this application.</p>
      <Link to="/">Go to the home page</Link>
    </section>
  )
}

export default NotFound
