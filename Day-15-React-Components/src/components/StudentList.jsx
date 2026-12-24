import StudentCard from './StudentCard'

// Component composition: StudentList is built from many StudentCard components.
function StudentList({ students }) {
  return (
    <section className="exercise">
      <h2>All students ({students.length})</h2>
      <div className="grid">
        {/* map() turns every student object into a StudentCard; "key" helps React track each item */}
        {students.map((student) => (
          <StudentCard key={student.id} student={student} />
        ))}
      </div>
    </section>
  )
}

export default StudentList
