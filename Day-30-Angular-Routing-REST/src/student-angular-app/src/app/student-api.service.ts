import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map } from 'rxjs';
import { Student } from './student.service';

@Injectable({ providedIn: 'root' })
export class StudentApiService {
  private http = inject(HttpClient);
  private url = '/api/students'; // proxied to Spring Boot (proxy.conf.json)

  getStudents() {
    // Accepts a plain list or a paginated response with "content"
    return this.http.get<Student[] | { content: Student[] }>(this.url)
      .pipe(map(r => (Array.isArray(r) ? r : r.content)));
  }
  getStudent(id: string) {
    return this.http.get<Student>(`${this.url}/${id}`);
  }
  addStudent(student: Omit<Student, 'studentId'>) {
    return this.http.post<Student>(this.url, student);
  }
}
