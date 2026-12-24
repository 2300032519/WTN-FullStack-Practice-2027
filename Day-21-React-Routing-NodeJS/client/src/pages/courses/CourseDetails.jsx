import { Link, useNavigate, useParams } from 'react-router-dom'
import { courses, students } from '../../data/data'

function CourseDetails() {
  const { courseId } = useParams()
  const navigate = useNavigate()
  const course = courses.find((c) => String(c.id) === courseId)

  if (!course) {
    return (
      <div className="card">
        <h2>Course not found</h2>
        <p>There is no course with the id "{courseId}".</p>
        <Link to="/courses">Back to the course list</Link>
      </div>
    )
  }

  // students who have marks in this course
  const enrolled = students.filter((s) => s.subjects.some((subject) => subject.course === course.name))

  return (
    <div className="card">
      <h2>{course.name}</h2>
      <p>
        {course.credits} credits - {course.department} department
      </p>
      <h3>Enrolled students ({enrolled.length})</h3>
      <ul>
        {enrolled.map((s) => (
          <li key={s.id}>
            {/* a link from one dynamic page to another */}
            <Link to={`/students/${s.id}`}>{s.name}</Link>
          </li>
        ))}
      </ul>
      <button className="secondary" onClick={() => navigate('/courses')}>
        All courses
      </button>
    </div>
  )
}

export default CourseDetails
