// Exercise 1: a component that receives its data through PROPS.
// Props are the inputs of a component: they are passed by the parent and are READ-ONLY.
function StudentCard({ id, name, department, marks }) {
  const passed = marks >= 40

  return (
    <article className="card student-card">
      <h3>{name}</h3>
      <p>Student ID: {id}</p>
      <p>Department: {department}</p>
      <p>Marks: {marks}</p>
      <span className={passed ? 'badge pass' : 'badge fail'}>{passed ? 'Pass' : 'Fail'}</span>
    </article>
  )
}

export default StudentCard
