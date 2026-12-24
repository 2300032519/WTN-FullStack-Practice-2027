// A React component is a JavaScript function whose name starts with a capital letter
// and that returns JSX (HTML-like syntax).
// Computed once, outside the component: a component should give the same output every time it renders
const today = new Date().toDateString()

function Welcome() {
  // The student whose information is displayed (a plain JavaScript object)
  const student = {
    id: 1,
    name: 'Anitha Reddy',
    rollNumber: '23CS001',
    department: 'CSE',
    year: 'Final Year',
    college: 'KL University',
    cgpa: 9.1,
  }

  return (
    <section className="welcome card">
      <h1>Welcome to the Student Management System</h1>
      {/* Curly braces put a JavaScript value or expression into the JSX */}
      <p>Hello, {student.name}! Today is {today}.</p>

      <dl>
        <dt>Student ID</dt>
        <dd>{student.id}</dd>
        <dt>Roll number</dt>
        <dd>{student.rollNumber}</dd>
        <dt>Department</dt>
        <dd>{student.department}</dd>
        <dt>Year</dt>
        <dd>{student.year}</dd>
        <dt>College</dt>
        <dd>{student.college}</dd>
        <dt>CGPA</dt>
        <dd>
          {student.cgpa} {student.cgpa >= 9 ? '(Distinction)' : ''}
        </dd>
      </dl>
    </section>
  )
}

export default Welcome
