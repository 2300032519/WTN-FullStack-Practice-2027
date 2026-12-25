import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-student-profile',
  templateUrl: './student-profile.html',
  styleUrl: './student-profile.css',
})
export class StudentProfile {
  @Input({ required: true }) student!: {
    studentId: number; studentName: string; department: string; email: string; marks: number;
  };
}
