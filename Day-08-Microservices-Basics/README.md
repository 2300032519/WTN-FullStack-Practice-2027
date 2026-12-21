# Day 08 - Microservices Fundamentals (independent services)

**Concepts:** microservice, single responsibility, database per service, independent deployment.

The Day 7 monolith is split into **three independent Spring Boot projects**:

| Service | Project folder | Port | Own database | Owns |
|---|---|---|---|---|
| Student Service | `student-service/` | 8085 | `studentdb_ms` | students **and departments** |
| Course Service | `course-service/` | 8086 | `coursedb_ms` | courses |
| Marks Service | `marks-service/` | 8087 | `marksdb_ms` | marks |

```mermaid
graph LR
    Client[Postman / Client] --> S[Student Service :8085]
    Client --> C[Course Service :8086]
    Client --> M[Marks Service :8087]
    S --> SDB[(studentdb_ms)]
    C --> CDB[(coursedb_ms)]
    M --> MDB[(marksdb_ms)]
```
No arrows between the services: **on Day 8 they do not call each other at all.**
(The Department module of the monolith moved into the Student Service, because students and departments change together.)

## Exercises
| Exercise | Where |
|---|---|
| 1. Independent Spring Boot projects | three folders, each with its own `pom.xml`, `main` class and `application.properties` |
| 2. Separate controllers and services | `StudentController/Service`, `CourseController/Service`, `MarksController/Service` (plus `DepartmentController/Service`) |
| 3. Separate databases | `studentdb_ms`, `coursedb_ms`, `marksdb_ms` (created automatically; check with `sql/verify.sql`) |
| 4. Test each service independently | `postman/` has one collection per service |

## Run (3 terminals)
Set the MySQL password first (PowerShell: `$env:DB_PASSWORD="your_password"`; Linux/Mac: `export DB_PASSWORD=...`). Then:
```bash
cd student-service && mvn spring-boot:run    # http://localhost:8085
cd course-service  && mvn spring-boot:run    # http://localhost:8086
cd marks-service   && mvn spring-boot:run    # http://localhost:8087
```
Each starts with sample data. Swagger UI of each service: `http://localhost:<port>/swagger-ui.html`.

## Endpoints
| Service | Endpoints |
|---|---|
| Student (8085) | `/students` (POST, GET, GET /{id}, PUT /{id}), `/departments` (POST, GET, GET /{id}, PUT /{id}) |
| Course (8086) | `/courses` (POST, GET, GET /{id}), `GET /courses/department/{departmentId}` |
| Marks (8087) | `/marks` (POST, GET, PUT /{id}), `GET /marks/student/{studentId}`, `GET /marks/course/{courseId}` |

## Test and screenshots (Exercise 4)
1. Import the 3 collections from `postman/` (every request has a status test) and run each one.
2. **Prove independence:** stop the Course Service (Ctrl+C). The Student and Marks services still respond normally. Screenshot a successful call to 8085 or 8087 with the Course Service stopped.
3. Screenshot the three databases in MySQL Workbench (`sql/verify.sql`).

## An important observation (the reason for Day 9)
Because the services do not talk to each other, nothing stops bad references. The collections include requests marked *"accepted: no check yet"*:
`POST /marks` for student 99 and `POST /courses` with department 99 both succeed, although those do not exist.
In the monolith this was checked by an in-process call (`MarksService -> StudentService`); in microservices that check needs a **network call** to the other service. Day 9 adds it with Eureka and OpenFeign.
(Day 9 uses fresh databases, so these test records do not matter.)

## Viva points
- **What is a microservice?** A small, independently deployable service with one business responsibility and its own data.
- **Why a database per service?** Loose coupling: a service can change its schema, scale or fail without breaking the others. The price: no database joins or foreign keys across services, so consistency must be handled in code.
- **Why only ids across services?** `Marks` stores `studentId` and `courseId`, not objects, because the real data lives in another service.
- **Why did Department move into the Student Service?** Services should be split by business capability; departments were only used together with students here.
