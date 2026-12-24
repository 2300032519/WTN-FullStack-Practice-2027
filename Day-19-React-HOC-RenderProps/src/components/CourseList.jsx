// Another normal component.
function CourseList({ courses }) {
  return (
    <div className="card">
      <h3>Course list</h3>
      <ul>
        {courses.map((c) => (
          <li key={c.id}>
            {c.name} - {c.credits} credits ({c.department})
          </li>
        ))}
      </ul>
    </div>
  )
}

export default CourseList
