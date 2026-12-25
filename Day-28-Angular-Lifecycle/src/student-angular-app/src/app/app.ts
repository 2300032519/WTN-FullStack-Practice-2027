import { Component } from '@angular/core';
import { Header } from './header/header';
import { Footer } from './footer/footer';
import { Home } from './home/home';
import { Student } from './student/student';
import { StudentDirectory } from './student-directory/student-directory';
import { Parent } from './parent/parent';
import { LifecycleDemo } from './lifecycle-demo/lifecycle-demo';

@Component({
  selector: 'app-root',
  imports: [Header, Footer, Home, Student, StudentDirectory, Parent, LifecycleDemo],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}
