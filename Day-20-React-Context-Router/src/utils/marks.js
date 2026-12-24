export function averageMarks(student) {
  if (student.subjects.length === 0) return 0
  const total = student.subjects.reduce((sum, s) => sum + s.marks, 0)
  return Math.round((total / student.subjects.length) * 100) / 100
}
