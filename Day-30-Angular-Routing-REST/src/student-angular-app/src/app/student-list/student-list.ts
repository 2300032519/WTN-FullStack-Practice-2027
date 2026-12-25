import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StudentApiService } from '../student-api.service';
import { Student } from '../student.service';

@Component({
  selector: 'app-student-list',
  imports: [RouterLink],
  template: `
    <h2>Students</h2>
    @if (loading()) {
      <p>Loading...</p>
    } @else if (error()) {
      <p role="alert">{{ error() }}</p>
      <button (click)="load()">Retry</button>
    } @else {
      <ul>
        @for (s of students(); track s.studentId) {
          <li><a [routerLink]="['/students', s.studentId]">{{ s.studentName }}</a> - {{ s.department }} - {{ s.marks }}</li>
        } @empty {
          <li>No students found.</li>
        }
      </ul>
    }`,
})
export class StudentList implements OnInit {
  private api = inject(StudentApiService);
  students = signal<Student[]>([]);
  loading = signal(true);
  error = signal('');

  ngOnInit() { this.load(); }

  load() {
    this.loading.set(true);
    this.error.set('');
    this.api.getStudents().subscribe({
      next: list => { this.students.set(list); this.loading.set(false); },
      error: e => { this.error.set(`Could not load students (status ${e.status}). Is Spring Boot running?`); this.loading.set(false); },
    });
  }
}
