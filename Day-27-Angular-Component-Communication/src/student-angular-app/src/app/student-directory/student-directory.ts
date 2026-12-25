import { Component } from '@angular/core';
import { CurrencyPipe, DatePipe, DecimalPipe, LowerCasePipe, NgClass, NgFor, NgIf, NgStyle, NgSwitch, NgSwitchCase, NgSwitchDefault, UpperCasePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-student-directory',
  imports: [FormsModule, NgClass, NgStyle, NgIf, NgFor, NgSwitch, NgSwitchCase, NgSwitchDefault,
    UpperCasePipe, LowerCasePipe, DatePipe, CurrencyPipe, DecimalPipe],
  templateUrl: './student-directory.html',
  styleUrl: './student-directory.css',
})
export class StudentDirectory {
  departments = ['All', 'CSE', 'ECE', 'IT'];
  department = 'All';
  students = [
    { studentId: 1, studentName: 'Asha', department: 'CSE', email: 'Asha@Example.com', marks: 85, joinedOn: new Date(2024, 6, 15), fee: 45000 },
    { studentId: 2, studentName: 'Ravi', department: 'ECE', email: 'Ravi@Example.com', marks: 38, joinedOn: new Date(2024, 7, 1), fee: 42000 },
    { studentId: 3, studentName: 'Kiran', department: 'IT', email: 'Kiran@Example.com', marks: 91, joinedOn: new Date(2023, 6, 20), fee: 43500 },
  ];

  get filtered() {
    return this.students.filter(s => this.department === 'All' || s.department === this.department);
  }
}
