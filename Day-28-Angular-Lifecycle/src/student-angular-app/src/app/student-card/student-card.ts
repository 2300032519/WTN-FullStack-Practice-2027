import { Component, EventEmitter, Input, Output } from '@angular/core';
import { StudentInfo } from '../student-info';

@Component({
  selector: 'app-student-card',
  templateUrl: './student-card.html',
  styleUrl: './student-card.css',
})
export class StudentCard {
  @Input({ required: true }) student!: StudentInfo;
  @Output() studentSelected = new EventEmitter<StudentInfo>();

  select() {
    this.studentSelected.emit(this.student);
  }
}
