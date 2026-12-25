import { Routes } from '@angular/router';
import { Home } from './home/home';
import { StudentList } from './student-list/student-list';
import { StudentDetail } from './student-detail/student-detail';
import { AddStudent } from './add-student/add-student';
import { Practice } from './practice/practice';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: Home },
  { path: 'students', component: StudentList },
  { path: 'students/:id', component: StudentDetail },
  { path: 'add-student', component: AddStudent },
  { path: 'practice', component: Practice },
  { path: '**', redirectTo: 'home' },
];
