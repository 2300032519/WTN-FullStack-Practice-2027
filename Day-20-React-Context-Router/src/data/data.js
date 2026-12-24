// Sample data. The subject marks are the same as in the Spring Boot sample data.
// On Day 22 this data comes from the REST API instead.
export const students = [
  {
    id: 1, name: 'Anitha Reddy', department: 'CSE', email: 'anitha@example.com',
    subjects: [{ course: 'Java Programming', marks: 88 }, { course: 'DBMS', marks: 92 }, { course: 'Data Structures', marks: 79 }],
  },
  {
    id: 2, name: 'Ravi Kumar', department: 'ECE', email: 'ravi@example.com',
    subjects: [{ course: 'Digital Electronics', marks: 72 }],
  },
  {
    id: 3, name: 'Suresh Babu', department: 'IT', email: 'suresh@example.com',
    subjects: [{ course: 'Web Technologies', marks: 65 }],
  },
  {
    id: 4, name: 'Priya Sharma', department: 'CSE', email: 'priya@example.com',
    subjects: [{ course: 'Java Programming', marks: 91 }, { course: 'DBMS', marks: 85 }],
  },
  {
    id: 5, name: 'Kiran Teja', department: 'ECE', email: 'kiran@example.com',
    subjects: [{ course: 'Digital Electronics', marks: 78 }],
  },
  {
    id: 6, name: 'Divya Sree', department: 'CSE', email: 'divya@example.com',
    subjects: [{ course: 'Java Programming', marks: 95 }, { course: 'Data Structures', marks: 90 }],
  },
]

export const courses = [
  { id: 1, name: 'Java Programming', credits: 4, department: 'CSE' },
  { id: 2, name: 'DBMS', credits: 3, department: 'CSE' },
  { id: 3, name: 'Digital Electronics', credits: 3, department: 'ECE' },
  { id: 4, name: 'Web Technologies', credits: 3, department: 'IT' },
  { id: 5, name: 'Data Structures', credits: 4, department: 'CSE' },
]
