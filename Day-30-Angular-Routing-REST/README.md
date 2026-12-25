# Day 30 - Angular Routing and REST API Integration

## Run
1. Start MySQL, then your Spring Boot application on port 8080.
2. Then:

        cd src/student-angular-app
        npm install
        npx ng serve -o

If the backend uses another port, edit `proxy.conf.json` and restart `ng serve`.
The proxy sends `/api/students` to `http://localhost:8080/students`, so no CORS setup is needed.

Expected backend: `GET /students`, `GET /students/{id}`, `POST /students`, with fields
`studentId`, `studentName`, `department` (text), `email`, `marks`.

## Exercises
1. Routes: `/home`, `/students`, `/students/:id`, `/add-student` (`app.routes.ts`)
2. `RouterLink` in the header and list, `RouterOutlet` in `app.html`
3. Dynamic routing: `/students/:id`
4. `HttpClient`: `student-api.service.ts`
5. Records come from MySQL through the API
6. Loading and error messages, with Retry on the list

Earlier days' demos are at `/practice`.

## Screenshots
Add to `screenshots/`: the list, a detail page, add student, the new row in MySQL,
and the error message with the backend stopped.
