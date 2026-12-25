import { Component } from '@angular/core';
import { Child } from '../child/child';
import { StudentCard } from '../student-card/student-card';
import { StudentInfo } from '../student-info';

@Component({
  selector: 'app-parent',
  imports: [Child, StudentCard],
  templateUrl: './parent.html',
  styleUrl: './parent.css',
})
export class Parent {
  students: StudentInfo[] = [
    { studentId: 1, studentName: 'Asha', department: 'CSE', marks: 85 },
    { studentId: 2, studentName: 'Ravi', department: 'ECE', marks: 72 },
    { studentId: 3, studentName: 'Kiran', department: 'IT', marks: 91 },
  ];
  selected?: StudentInfo;

  onSelected(student: StudentInfo) {
    this.selected = student;
  }
}
