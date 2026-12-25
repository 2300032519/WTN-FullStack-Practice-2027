import { Injectable } from '@angular/core';

export interface Student {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

@Injectable({ providedIn: 'root' })
export class StudentService {
  private students: Student[] = [
    { studentId: 1, studentName: 'Asha', department: 'CSE', email: 'asha@example.com', marks: 85 },
    { studentId: 2, studentName: 'Ravi', department: 'ECE', email: 'ravi@example.com', marks: 72 },
    { studentId: 3, studentName: 'Kiran', department: 'IT', email: 'kiran@example.com', marks: 91 },
  ];

  getStudents(): Student[] {
    return this.students.map(s => ({ ...s }));
  }

  getStudentById(id: number): Student | undefined {
    const found = this.students.find(s => s.studentId === id);
    return found && { ...found };
  }

  addStudent(student: Omit<Student, 'studentId'>): Student {
    const studentId = Math.max(0, ...this.students.map(s => s.studentId)) + 1;
    const added = { ...student, studentId };
    this.students.push(added);
    return { ...added };
  }

  updateStudent(student: Student): void {
    this.students = this.students.map(s => (s.studentId === student.studentId ? { ...student } : s));
  }

  deleteStudent(id: number): void {
    this.students = this.students.filter(s => s.studentId !== id);
  }
}
