# Day 07 - Introduction to Microservices (the monolith)

**Concepts:** monolithic architecture, module dependencies, monolith vs microservices.

## What this project is
A monolithic Student Management application: **one** Spring Boot app, **one** database, four modules
(Department, Student, Course, Marks). It is the starting point for splitting into microservices on Days 8-13.

Written parts of the exercise are in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md):
- Exercise 2: dependency table between the modules
- Exercise 3: architecture diagram (`docs/monolith-architecture.svg`)
- Exercise 4: monolith vs microservices comparison

![Monolithic architecture](docs/monolith-architecture.svg)

## Run
1. MySQL running on port 3306; set the password: `$env:DB_PASSWORD="your_password"` (PowerShell) or `export DB_PASSWORD=...`.
2. `mvn spring-boot:run` (the database `monolithdb` and its tables are created automatically, and sample data is loaded).
3. Swagger UI: http://localhost:8080/swagger-ui.html

## Endpoints
| Module | Endpoints |
|---|---|
| Department | `POST /departments`, `GET /departments`, `GET /departments/{id}`, `PUT /departments/{id}` |
| Student | `POST /students`, `GET /students`, `GET /students/{id}`, `PUT /students/{id}` |
| Course | `POST /courses`, `GET /courses`, `GET /courses/{id}`, `GET /courses/department/{departmentId}` |
| Marks | `POST /marks`, `GET /marks`, `GET /marks/student/{studentId}`, `GET /marks/student/{studentId}/report`, `PUT /marks/{marksId}` |

Sample request bodies:
```json
POST /students  { "studentName": "Himasri", "email": "himasri@example.com", "departmentId": 1 }
POST /courses   { "courseName": "Operating Systems", "credits": 4, "departmentId": 1 }
POST /marks     { "studentId": 1, "courseId": 1, "marks": 88 }
```

## Module dependencies (see docs for details)
`Marks -> Student`, `Marks -> Course`, `Student -> Department`, `Course -> Department`.
For example, `POST /marks` with an unknown student returns 404 because `MarksService` asks `StudentService`.

## Testing
Import `postman/Day07-Monolith.postman_collection.json` (4 folders, one per module; each request has a status test).
Run the folders in order the first time. Save screenshots in `screenshots/`, including the
`GET /marks/student/1/report` response, which combines data from all four modules.
Also take a screenshot of the 4 tables in MySQL Workbench (`USE monolithdb; SHOW TABLES;`).
