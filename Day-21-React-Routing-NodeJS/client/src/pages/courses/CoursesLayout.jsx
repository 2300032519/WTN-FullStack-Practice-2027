import { Outlet } from 'react-router-dom'

function CoursesLayout() {
  return (
    <section>
      <h1>Courses</h1>
      <Outlet />
    </section>
  )
}

export default CoursesLayout
