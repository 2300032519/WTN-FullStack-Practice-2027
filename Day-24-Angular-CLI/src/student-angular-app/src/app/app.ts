import { Component } from '@angular/core';
import { Header } from './header/header';
import { Footer } from './footer/footer';
import { Home } from './home/home';
import { Student } from './student/student';

@Component({
  selector: 'app-root',
  imports: [Header, Footer, Home, Student],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}
