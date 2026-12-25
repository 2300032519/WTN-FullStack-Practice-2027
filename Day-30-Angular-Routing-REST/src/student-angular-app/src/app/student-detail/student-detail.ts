import { Component, Input, OnChanges, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StudentApiService } from '../student-api.service';
import { Student } from '../student.service';

@Component({
  selector: 'app-student-detail',
  imports: [RouterLink],
  template: `
    <h2>Student Details</h2>
    @if (error()) {
      <p role="alert">{{ error() }}</p>
    } @else if (student(); as s) {
      <p><b>ID:</b> {{ s.studentId }}</p>
      <p><b>Name:</b> {{ s.studentName }}</p>
      <p><b>Department:</b> {{ s.department }}</p>
      <p><b>Email:</b> {{ s.email }}</p>
      <p><b>Marks:</b> {{ s.marks }}</p>
    } @else {
      <p>Loading...</p>
    }
    <a routerLink="/students">Back to list</a>`,
})
export class StudentDetail implements OnChanges {
  @Input() id = ''; // filled from the :id route parameter
  private api = inject(StudentApiService);
  student = signal<Student | undefined>(undefined);
  error = signal('');

  // Runs on every id change, because the router reuses this component
  ngOnChanges() {
    this.student.set(undefined);
    this.error.set('');
    this.api.getStudent(this.id).subscribe({
      next: s => this.student.set(s),
      error: e => this.error.set(e.status === 404 ? 'Student not found.' : `Could not load student (status ${e.status}).`),
    });
  }
}
