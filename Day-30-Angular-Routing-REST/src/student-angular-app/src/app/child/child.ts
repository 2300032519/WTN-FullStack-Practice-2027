import { Component, EventEmitter, Input, Output } from '@angular/core';
import { StudentInfo } from '../student-info';

@Component({
  selector: 'app-child',
  templateUrl: './child.html',
  styleUrl: './child.css',
})
export class Child {
  @Input({ required: true }) student!: StudentInfo;
  @Output() studentSelected = new EventEmitter<StudentInfo>();

  select() {
    this.studentSelected.emit(this.student);
  }
}
