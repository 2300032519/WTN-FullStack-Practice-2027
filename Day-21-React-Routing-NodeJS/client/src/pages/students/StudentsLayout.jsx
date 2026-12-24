import { Outlet } from 'react-router-dom'

// Exercise 1: NESTED ROUTING. This is the parent route "/students".
// Its heading stays on the screen while the <Outlet /> shows the child route (the list or one student).
function StudentsLayout() {
  return (
    <section>
      <h1>Students</h1>
      <Outlet />
    </section>
  )
}

export default StudentsLayout
