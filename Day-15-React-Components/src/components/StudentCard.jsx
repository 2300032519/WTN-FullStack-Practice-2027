// A reusable component: the same card is used for every student.
// The student arrives through "props" (the properties passed by the parent; Day 16 explains props in detail).
function StudentCard({ student }) {
  const passed = student.marks >= 40

  return (
    <article className="card student-card">
      <h3>{student.name}</h3>
      <p>ID: {student.id}</p>
      <p>Department: {student.department}</p>
      <p>Marks: {student.marks}</p>
      {/* Conditional rendering with a ternary operator */}
      <span className={passed ? 'badge pass' : 'badge fail'}>{passed ? 'Pass' : 'Fail'}</span>
    </article>
  )
}

export default StudentCard
