import { Link } from 'react-router-dom'
import { courses } from '../../data/data'

function CourseList() {
  return (
    <div className="grid">
      {courses.map((c) => (
        <article className="card" key={c.id}>
          <h3>
            <Link to={`/courses/${c.id}`}>{c.name}</Link>
          </h3>
          <p>Credits: {c.credits}</p>
          <p>Department: {c.department}</p>
        </article>
      ))}
    </div>
  )
}

export default CourseList
