import { Component, OnInit } from '@angular/core';
import { LifecycleChild } from '../lifecycle-child/lifecycle-child';

@Component({
  selector: 'app-lifecycle-demo',
  imports: [LifecycleChild],
  templateUrl: './lifecycle-demo.html',
})
export class LifecycleDemo implements OnInit {
  students: string[] = [];
  index = 0;
  visible = true;

  ngOnInit() {
    this.students = ['Asha', 'Ravi', 'Kiran'];
    console.log('ngOnInit: student records loaded', this.students);
  }
  next() { this.index = (this.index + 1) % this.students.length; }
  toggle() { this.visible = !this.visible; }
}
