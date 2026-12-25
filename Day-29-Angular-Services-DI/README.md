# Day 29 - Angular Services and Dependency Injection

## Run
    cd src/student-angular-app
    npm install
    npx ng serve -o

## Exercises
1. `StudentService`: `app/student.service.ts`
2. Student data moved from the Student component into the service
3. Service injected into the Student component with `inject()`
4. `getStudents()`, `getStudentById()`, `addStudent()`, `updateStudent()`, `deleteStudent()`
5. Dependency injection: Angular creates the service and hands it to the component.
   `providedIn: 'root'` means one shared instance for the whole app.

Data is kept in memory, so it resets when the page is reloaded.

## Screenshots
Add to `screenshots/`: the list, after Add, after Update, after Delete, and Find with ID 99.
