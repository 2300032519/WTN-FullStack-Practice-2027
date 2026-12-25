import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { StudentProfile } from '../student-profile/student-profile';
import { Student as StudentModel, StudentService } from '../student.service';

@Component({
  selector: 'app-student',
  imports: [FormsModule, StudentProfile],
  templateUrl: './student.html',
  styleUrl: './student.css',
})
export class Student {
  // Dependency injection: Angular supplies the service instance
  private studentService = inject(StudentService);

  students = this.studentService.getStudents();
  selected?: StudentModel = this.studentService.getStudentById(1);
  searchId = 1;
  message = '';
  newStudent = this.emptyStudent();

  view(id: number) {
    this.selected = this.studentService.getStudentById(id);
    this.message = this.selected ? '' : `No student with ID ${id}`;
  }

  add() {
    if (!this.newStudent.studentName.trim()) {
      this.message = 'Name is required';
      return;
    }
    this.selected = this.studentService.addStudent(this.newStudent);
    this.newStudent = this.emptyStudent();
    this.refresh('Student added');
  }

  update() {
    this.studentService.updateStudent(this.selected!);
    this.refresh('Student updated');
  }

  remove(id: number) {
    this.studentService.deleteStudent(id);
    if (this.selected?.studentId === id) this.selected = undefined;
    this.refresh('Student deleted');
  }

  private refresh(message: string) {
    this.students = this.studentService.getStudents();
    this.message = message;
  }

  private emptyStudent() {
    return { studentName: '', department: 'CSE', email: '', marks: 0 };
  }
}
