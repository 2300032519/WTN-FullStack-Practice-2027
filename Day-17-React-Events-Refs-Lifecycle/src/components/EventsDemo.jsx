import { useState } from 'react'

// Exercise 1: the three most used events - onClick, onChange and onSubmit.
function EventsDemo() {
  const [clicks, setClicks] = useState(0)
  const [name, setName] = useState('')
  const [added, setAdded] = useState([])

  // onSubmit: the browser would reload the page by default, so preventDefault() stops that
  const handleSubmit = (event) => {
    event.preventDefault()
    if (name.trim() === '') return
    setAdded((previous) => [...previous, name.trim()])
    setName('')
  }

  return (
    <div className="card">
      <h3>onClick</h3>
      <button onClick={() => setClicks(clicks + 1)}>Clicked {clicks} times</button>

      <h3 className="spaced">onChange and onSubmit</h3>
      <form onSubmit={handleSubmit} className="row">
        <input
          value={name}
          onChange={(event) => setName(event.target.value)}
          placeholder="Type a student name"
          aria-label="Student name"
        />
        <button type="submit">Add student</button>
      </form>
      <p className="muted">You are typing: {name}</p>
      <ul>
        {added.map((n, index) => (
          <li key={index}>{n}</li>
        ))}
      </ul>
    </div>
  )
}

export default EventsDemo
