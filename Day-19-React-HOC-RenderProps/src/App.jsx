import { useState } from 'react'
import withLogger from './hoc/withLogger'
import StudentList from './components/StudentList'
import CourseList from './components/CourseList'
import LogViewer from './components/LogViewer'
import ListFilter from './components/ListFilter'
import MouseTracker from './components/MouseTracker'
import { courses, students } from './data/data'
import './App.css'

// Exercise 2: wrap StudentList and CourseList with the HOC.
// This is done OUTSIDE the component, once. (Creating a HOC inside render would remount the component each time.)
const LoggedStudentList = withLogger(StudentList)
const LoggedCourseList = withLogger(CourseList)

function App() {
  const [showCourses, setShowCourses] = useState(true)
  const [count, setCount] = useState(students.length - 2)

  return (
    <div className="app">
      <h1>Higher Order Components and Render Props</h1>

      <section className="exercise">
        <h2>Exercises 1 and 2 - withLogger HOC</h2>
        <p className="muted">
          Both lists are wrapped by <code>withLogger</code>. Change their props or remove one from the page and watch the logger output.
        </p>
        <div className="row spaced">
          <button onClick={() => setCount((c) => Math.min(c + 1, students.length))}>Show one more student</button>
          <button onClick={() => setCount((c) => Math.max(c - 1, 0))}>Show one student less</button>
          <button className="secondary" onClick={() => setShowCourses((v) => !v)}>
            {showCourses ? 'Remove' : 'Show'} course list
          </button>
        </div>
        <div className="two-columns">
          <LoggedStudentList students={students.slice(0, count)} />
          {showCourses && <LoggedCourseList courses={courses} />}
        </div>
        <LogViewer />
      </section>

      <section className="exercise">
        <h2>Exercise 3 - Render props</h2>
        <div className="two-columns">
          <div className="card">
            <h3>ListFilter showing a list</h3>
            <ListFilter items={students} fields={['name', 'department']}>
              {(filtered) => (
                <ul>
                  {filtered.map((s) => (
                    <li key={s.id}>
                      {s.name} - {s.department}
                    </li>
                  ))}
                </ul>
              )}
            </ListFilter>
          </div>
          <div className="card">
            <h3>The same ListFilter showing only a count</h3>
            <ListFilter items={students} fields={['name', 'department']}>
              {(filtered) => <p>{filtered.length} matching students</p>}
            </ListFilter>
          </div>
        </div>
        <MouseTracker render={({ x, y }) => <p>Move the mouse here: x = <strong>{x}</strong>, y = <strong>{y}</strong></p>} />
      </section>
    </div>
  )
}

export default App
