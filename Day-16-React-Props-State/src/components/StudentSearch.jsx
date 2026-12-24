import { useState } from 'react'
import StudentCard from './StudentCard'
import { students } from '../data/students'

// Exercise 4: search. The text typed by the user is state; the filtered list is derived from it.
function StudentSearch() {
  const [query, setQuery] = useState('')

  const text = query.trim().toLowerCase()
  const results = students.filter(
    (s) => s.name.toLowerCase().includes(text) || s.department.toLowerCase().includes(text),
  )

  return (
    <div>
      <div className="row">
        <input
          type="search"
          value={query}
          onChange={(event) => setQuery(event.target.value)}
          placeholder="Search by name or department"
          aria-label="Search students"
        />
        <span className="muted">
          {results.length} of {students.length} students
        </span>
      </div>

      {results.length === 0 ? (
        <p className="muted">No students found.</p>
      ) : (
        <div className="grid search-results">
          {results.map((s) => (
            <StudentCard key={s.id} id={s.id} name={s.name} department={s.department} marks={s.marks} />
          ))}
        </div>
      )}
    </div>
  )
}

export default StudentSearch
