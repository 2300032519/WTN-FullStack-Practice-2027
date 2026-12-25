# Day 23 - React Mini Project: Student Management System

**Exercise 4:** the complete React application for the Student Management System, connected to the Spring Boot microservices.
It joins everything from Days 14-22: components, props and state, forms, routing, custom hooks, API integration, loading and error handling.

| Folder | What |
|---|---|
| `frontend/` | the React application (Vite + React Router) |
| *(backend)* | uses the backend of **`Day-22-React-Backend-Integration/backend`** (it has the Delete and Search endpoints; the older Day 13 backend does not) |

```
React (5173)  -->  API Gateway :8090  -->  Student Service :8085   (students, departments, courses of a department)
                                      -->  Course Service  :8086   (courses)
                                      -->  Marks Service   :8087   (marks, student report)
```

## Run
1. Start the backend from `Day-22-React-Backend-Integration/backend` (Kafka, Eureka, the three services, the gateway; see its README).
2. Frontend:
   ```bash
   cd frontend
   npm install
   npm run dev          # http://localhost:5173
   ```
   The gateway address is in `frontend/.env` (`VITE_API_BASE_URL`).

## Features
| Page | Address | What it does | API calls (all through the gateway) |
|---|---|---|---|
| **Dashboard** | `/` | totals of students, courses and marks entries, average marks, grade distribution (bar chart), students per department, top 3 students | `GET /students`, `GET /courses`, `GET /marks` |
| **Students** | `/students` | register, list, update, delete (with confirmation) and search students | `GET/POST /students`, `PUT/DELETE /students/{id}`, `GET /students/search?q=`, `GET /departments` |
| **Student details** | `/students/:id` | student data, **marks report** with average and overall grade, and the **courses of the student's department** | `GET /students/{id}`, `GET /marks/student/{id}/report`, `GET /students/{id}/courses` |
| **Courses** | `/courses` | list courses, add a course | `GET/POST /courses`, `GET /departments` |
| **Marks** | `/marks` | add marks for a student and a course, correct marks in the table | `GET/POST /marks`, `PUT /marks/{id}`, `GET /students`, `GET /courses` |
| 404 | any other address | friendly "page not found" | |

### Things worth showing in the demo
- **One page, three microservices:** the student details page gets its data from the Student, Marks and Course services (the report is built by the Marks Service, which calls the other two with Feign).
- **Resilience4J in the user interface:** stop the Course Service and open a student's page: the marks report still shows, and the course list is replaced by an amber warning *"Course Service is currently unavailable..."* (the circuit breaker fallback of Day 11). Start the service again and reload.
- **Errors of the backend are shown, not hidden:** a duplicate e-mail (409), an unknown department (404), marks above 100 (400, shown under the field), an existing student/course pair (409).
- **Loading and error states everywhere**, with a **Try again** button; stop the gateway to see the "Cannot reach the server" message.
- **Event-driven delete:** delete a student; the Marks Service removes their marks through Kafka (check the Marks page).

## Project structure
```
frontend/src/
+-- api/            client.js (the only fetch), studentApi.js, courseApi.js, marksApi.js, departmentApi.js
+-- hooks/          useFetch.js  -> { data, loading, error, reload }
+-- components/     Layout, Loading, ErrorMessage, Notice, SearchBar, StudentForm, StudentTable
+-- pages/          Dashboard, Students, StudentDetails, Courses, Marks, NotFound
+-- App.jsx         routes        main.jsx  BrowserRouter
```

## Design decisions (good answers for the viva)
1. **API layer separate from components.** Components call `studentApi.create(...)`; they know nothing about URLs, headers or `fetch`. Changing the backend address or switching to Axios touches one file.
2. **`useFetch` custom hook.** Every request has the same three states (loading, error, data); the hook removes that repetition and prevents an old response from overwriting a newer one.
3. **The Marks Service returns ids only**, so the Marks and Dashboard pages load the students and courses too and match the names in the browser. (A real project could add a "view" endpoint in the backend that returns names; that would move the work to the server.)
4. **Independent sections** on the details page: a failing service affects only its own section.
5. **Validation twice:** quick checks in the browser, the real rules in the backend, whose messages are displayed.
6. **No fake security.** The Day 20 demo login is not part of this project because the backend has no authentication; adding it for real means Spring Security + JWT at the gateway and sending the token from React (a possible next step).

## Screenshots to take (`screenshots/`)
1. Dashboard. 2. Students page (list, form, search). 3. Student details with the marks report and the department's courses.
4. The same page with the Course Service stopped (the amber warning). 5. Courses page. 6. Marks page, including a backend error message.
7. The browser DevTools **Network** tab with the calls to port 8090. 8. The Eureka dashboard with all services up.
9. The final GitHub repository page showing all the Day folders.

## Viva points
- **Explain the data flow when you click Save on the registration form.** Form state -> `onSubmit` -> `studentApi.create` -> `fetch POST` to the gateway -> routed to the Student Service -> validation -> MySQL -> JSON answer -> React shows the success message and reloads the list.
- **What is CORS and where is it configured?** The browser blocks cross-origin calls unless the server allows them; the API Gateway sends the allowing headers for the React dev server.
- **Why is state not stored for the totals and averages on the dashboard?** They are derived from the loaded data while rendering.
- **What happens if one microservice is down?** Its section shows an error (or the fallback), the rest of the application keeps working.
- **How would you improve it?** Pagination, authentication with JWT, a data library like React Query for caching, unit tests with React Testing Library, deployment with Docker.

## Final submission checklist (for the whole lab)
- [ ] every `Day-XX` folder pushed to GitHub, each with its `README.md` and `screenshots/`
- [ ] `node_modules/`, `target/` and `dist/` are **not** in the repository
- [ ] no real password in any file (the database password comes from the `DB_PASSWORD` environment variable)
- [ ] the repository link submitted to the faculty
