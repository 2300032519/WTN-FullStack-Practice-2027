import { courses } from '../data/data'

function Courses() {
  return (
    <section>
      <h1>Courses</h1>
      <div className="grid">
        {courses.map((c) => (
          <article className="card" key={c.id}>
            <h3>{c.name}</h3>
            <p>Credits: {c.credits}</p>
            <p>Department: {c.department}</p>
          </article>
        ))}
      </div>
    </section>
  )
}

export default Courses
