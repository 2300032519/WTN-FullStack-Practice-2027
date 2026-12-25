import { Component } from '@angular/core';
import { Student } from '../student/student';
import { StudentDirectory } from '../student-directory/student-directory';
import { Parent } from '../parent/parent';
import { LifecycleDemo } from '../lifecycle-demo/lifecycle-demo';

@Component({
  selector: 'app-practice',
  imports: [Student, StudentDirectory, Parent, LifecycleDemo],
  template: `<app-student /><app-student-directory /><app-parent /><app-lifecycle-demo />`,
})
export class Practice {}
