import { Component } from '@angular/core';

@Component({
  selector: 'app-student',
  templateUrl: './student.html',
  styleUrl: './student.css',
})
export class Student {
  students = [
    { studentId: 1, studentName: 'Asha', department: 'CSE', email: 'asha@example.com', marks: 85 },
    { studentId: 2, studentName: 'Ravi', department: 'ECE', email: 'ravi@example.com', marks: 72 },
    { studentId: 3, studentName: 'Kiran', department: 'IT', email: 'kiran@example.com', marks: 91 },
  ];
}
