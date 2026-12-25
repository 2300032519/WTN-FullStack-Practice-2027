import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { StudentApiService } from '../student-api.service';

@Component({
  selector: 'app-add-student',
  imports: [FormsModule],
  template: `
    <h2>Add Student</h2>
    <p><label>Name <input [(ngModel)]="student.studentName"></label></p>
    <p><label>Department <input [(ngModel)]="student.department"></label></p>
    <p><label>Email <input type="email" [(ngModel)]="student.email"></label></p>
    <p><label>Marks <input type="number" [(ngModel)]="student.marks"></label></p>
    <button [disabled]="saving()" (click)="save()">{{ saving() ? 'Saving...' : 'Save' }}</button>
    <p role="alert">{{ error() }}</p>`,
})
export class AddStudent {
  private api = inject(StudentApiService);
  private router = inject(Router);
  student = { studentName: '', department: '', email: '', marks: 0 };
  saving = signal(false);
  error = signal('');

  save() {
    this.saving.set(true);
    this.error.set('');
    this.api.addStudent(this.student).subscribe({
      next: () => this.router.navigate(['/students']),
      error: e => { this.error.set(`Could not save (status ${e.status}). Check the values and the backend.`); this.saving.set(false); },
    });
  }
}
