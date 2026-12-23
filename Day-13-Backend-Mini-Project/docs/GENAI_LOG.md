# Day 13 - GenAI and Backend Evaluation

**How GenAI was used:** the exercises below were done with an AI assistant (Claude). For each one this log shows the **prompt**, the **result**, and what was **checked by hand**, because AI output must always be verified before it is used.
Re-run the prompts in your own chat and add a screenshot of your session to `screenshots/`.

---

## Exercise 1 - GenAI generates sample REST API test cases

**Prompt used**
> You are a QA engineer. This is a Spring Boot microservices project (Student, Course and Marks services behind an API gateway on port 8090, circuit breaker on `GET /students/{id}/courses`, Kafka event on student registration). Marks must be 0-100, e-mail must be valid and unique, a (student, course) pair can have only one marks entry. Generate REST API test cases with positive, negative and boundary cases. Give id, request, input, expected status and expected result.

**Result (reviewed and corrected)**

| ID | Request | Input | Expected |
|---|---|---|---|
| ST-01 | `POST /api/students` | valid name, e-mail, `departmentId` 1 | 201, body has `studentId` and `departmentName` |
| ST-02 | `POST /api/students` | empty `studentName` | 400, `fieldErrors.studentName` |
| ST-03 | `POST /api/students` | e-mail `bad` | 400, `fieldErrors.email` |
| ST-04 | `POST /api/students` | `departmentId` missing | 400, `fieldErrors.departmentId` |
| ST-05 | `POST /api/students` | e-mail already used | 409 |
| ST-06 | `POST /api/students` | `departmentId` 99 | 404 |
| ST-07 | `POST /api/students` | malformed JSON | 400 |
| ST-08 | `GET /api/students/1` | - | 200 |
| ST-09 | `GET /api/students/999` | - | 404 |
| ST-10 | `GET /api/students/abc` | - | 400 (wrong type) |
| ST-11 | `PUT /api/students/2` | e-mail of another student | 409 |
| MK-01 | `POST /api/marks` | student 3, course 3, marks 70 | 201, grade `B` |
| MK-02 | `POST /api/marks` | marks **0** (boundary) | 201, grade `F` |
| MK-03 | `POST /api/marks` | marks **100** (boundary) | 201, grade `A+` |
| MK-04 | `POST /api/marks` | marks **100.1** and **-1** | 400 each |
| MK-05 | `POST /api/marks` | same (student, course) twice | 409 |
| MK-06 | `POST /api/marks` | `studentId` 99 | 404 (from the Student Service through Feign) |
| MK-07 | `POST /api/marks` | `courseId` 99 | 404 (from the Course Service through Feign) |
| MK-08 | `GET /api/marks/student/{id}/report` | student without marks | 200, `subjects` empty, `average` 0 |
| MK-09 | `GET /api/marks/student/999/report` | - | 404 |
| CB-01 | `GET /api/students/1/courses` | Course Service up | 200, `courseServiceAvailable` true |
| CB-02 | same | Course Service stopped | 200, `courseServiceAvailable` false, empty `courses` |
| CB-03 | `GET :8085/actuator/circuitbreakers` | after 3+ failed calls | state `OPEN`; `HALF_OPEN` after 10 s |
| KF-01 | `POST /api/students`, then `GET /api/marks/registered-students` | - | the new student is listed |
| KF-02 | `POST /api/students` | Kafka stopped | still 201 (event is lost, logged) |
| KF-03 | send the same event JSON twice with the console producer | - | only one row in `registered_students` |
| GW-01 | `GET /api/unknown` | - | 404 |
| GW-02 | any `GET /api/...` | - | response header `X-Served-Through: api-gateway` |

**Checked against the code:** the expected status codes come from this project's own rules (`GlobalExceptionHandler`: not found = **404**, duplicate = **409**, validation / malformed JSON / wrong type = **400**; Bean Validation limits on `marks` 0-100). Always do this check with AI-generated test cases: a generic AI answer often guesses 400 or 500 where the project really returns 409 or 404.
**Automated:** ST-01 to ST-10, MK-01 to MK-09, CB-01, KF-01, GW-01 are in `postman/Backend-Mini-Project.postman_collection.json`. The service rules are also unit-tested (see "JUnit and Mockito" below). CB-02, CB-03, KF-02, KF-03 need a service or Kafka to be stopped, so they are manual.

---

## Exercise 2 - GenAI explains a Spring Boot exception and suggests debugging steps

**Prompt used**
> Explain this exception from my Spring Boot microservice, give the most likely cause and a step-by-step debugging plan:
> `feign.FeignException$ServiceUnavailable: [503] during [GET] to [http://course-service/courses/department/1] [CourseClient#getCoursesByDepartment(Long)]: [Load balancer does not contain an instance for the service course-service]`

**Result**

*What it means.* The Student Service called `http://course-service/...`. The host `course-service` is not a real machine: it is a **service name**. Spring Cloud LoadBalancer asked Eureka for the instances registered as `COURSE-SERVICE` and got an empty list, so Feign made no HTTP call and returned its own 503. The error is about **discovery**, not about the code of the Course Service.

*Most likely causes (most probable first).*
1. The Course Service is not running (stopped, crashed at startup, or still starting).
2. It runs but is not registered: wrong `eureka.client.service-url.defaultZone`, or Eureka was started after it.
3. The name does not match: `@FeignClient(name = "course-service")` must equal `spring.application.name` of the Course Service (Eureka shows it in upper case).
4. It was just started or stopped and the Student Service has not refreshed its registry cache yet (30 seconds by default, 5 seconds in this project).

*Debugging steps.*
1. Open the Eureka dashboard (http://localhost:8761): is `COURSE-SERVICE` listed with status UP?
2. If not, look at the Course Service console: did it start? A MySQL error, a busy port (8086) or a missing `DB_PASSWORD` are common reasons.
3. Call the service directly, `GET http://localhost:8086/courses/department/1`. If this works, the service is fine and only the registration or the name is wrong.
4. Compare the three names: `spring.application.name`, the `@FeignClient(name=...)` value, and what the dashboard shows.
5. Check `eureka.client.service-url.defaultZone` in both services.
6. Wait for the registry refresh and repeat. If the 503 only appears while the Course Service is down, the behaviour is correct, and the circuit breaker fallback (Day 11) exists exactly for this case.

*Two more exceptions explained in short*
- `com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure`: the service cannot reach MySQL. Check that MySQL is running on port 3306, the URL, and that `DB_PASSWORD` is set in the terminal that starts the service.
- `Web server failed to start. Port 8085 was already in use`: another process (often an earlier run of the same service) holds the port. Stop it, or change `server.port`.

**How to verify the explanation yourself:** start everything, stop the Course Service, wait about 10 seconds and call `GET http://localhost:8085/students/1/courses`. With the circuit breaker you get the fallback; the 503 text above is what the Feign call raises inside (it appears in the Student Service log as *Fallback used ... because: ...*). Then open the Eureka dashboard to see `COURSE-SERVICE` missing, as steps 1 and 3 of the plan predict.

---

## Exercise 3 - GenAI generates SQL queries and the queries are verified

**Prompt used**
> My three MySQL databases are `studentdb_ms2` (departments, students), `coursedb_ms2` (courses) and `marksdb_ms2` (marks). Column names: students(student_id, student_name, email, department_id), departments(department_id, name), courses(course_id, course_name, credits, department_id), marks(marks_id, student_id, course_id, marks). Write MySQL 8 queries for: students with department, average marks per course, top scorer per course, students above the overall average, students without marks, per-department student count and average, and the grade distribution (A+ >= 90, A >= 80, B >= 70, C >= 60, D >= 50, else F).

**How the correctness was verified**
1. The schema and the sample data of `sql/sample-data.sql` were loaded into a test database with the same three schema names.
2. Every query was run and its result compared with an **independent calculation written in Python** (plain loops, no SQL).
3. Q5 was run a second time after adding a student without marks, to prove it finds one (on the sample data it correctly returns nothing).
4. Result: **all 7 queries matched** the independent calculation. The test database was SQLite, so the queries use only standard SQL that MySQL 8 shares (joins, `GROUP BY`, `HAVING`, `NOT EXISTS`, `CASE`, `ROW_NUMBER() OVER`). **Please also run `sql/queries.sql` in your MySQL Workbench and take a screenshot; the numbers must be the same as below.**

Note: the queries join tables of different service databases. That works for reports because the databases are on the same server; services themselves must never do it.

### Q1 - All students with their department name
```sql
SELECT s.student_id, s.student_name, d.name AS department
FROM studentdb_ms2.students s
JOIN studentdb_ms2.departments d ON s.department_id = d.department_id
ORDER BY s.student_id;
```
Verified result on the sample data:

| student_id | student_name | department |
|---|---|---|
| 1 | Anitha Reddy | CSE |
| 2 | Ravi Kumar | ECE |
| 3 | Suresh Babu | IT |
| 4 | Priya Sharma | CSE |
| 5 | Kiran Teja | ECE |
| 6 | Divya Sree | CSE |

### Q2 - Average marks and number of students per course
```sql
SELECT c.course_name, ROUND(AVG(m.marks), 2) AS avg_marks, COUNT(*) AS students
FROM marksdb_ms2.marks m
JOIN coursedb_ms2.courses c ON m.course_id = c.course_id
GROUP BY c.course_id, c.course_name
ORDER BY avg_marks DESC, c.course_name;
```
Verified result on the sample data:

| course_name | avg_marks | students |
|---|---|---|
| Java Programming | 91.33 | 3 |
| DBMS | 88.5 | 2 |
| Data Structures | 84.5 | 2 |
| Digital Electronics | 75.0 | 2 |
| Web Technologies | 65.0 | 1 |

### Q3 - Top scorer in each course
```sql
SELECT course_name, student_name, marks
FROM (
    SELECT c.course_name, s.student_name, m.marks,
           ROW_NUMBER() OVER (PARTITION BY c.course_id ORDER BY m.marks DESC) AS rn
    FROM marksdb_ms2.marks m
    JOIN studentdb_ms2.students s ON s.student_id = m.student_id
    JOIN coursedb_ms2.courses c ON c.course_id = m.course_id
) ranked
WHERE rn = 1
ORDER BY course_name;
```
Verified result on the sample data:

| course_name | student_name | marks |
|---|---|---|
| DBMS | Anitha Reddy | 92.0 |
| Data Structures | Divya Sree | 90.0 |
| Digital Electronics | Kiran Teja | 78.0 |
| Java Programming | Divya Sree | 95.0 |
| Web Technologies | Suresh Babu | 65.0 |

### Q4 - Students whose average is above the overall average
```sql
SELECT s.student_name, ROUND(AVG(m.marks), 2) AS avg_marks
FROM marksdb_ms2.marks m
JOIN studentdb_ms2.students s ON s.student_id = m.student_id
GROUP BY s.student_id, s.student_name
HAVING AVG(m.marks) > (SELECT AVG(marks) FROM marksdb_ms2.marks)
ORDER BY avg_marks DESC;
```
Verified result on the sample data:

| student_name | avg_marks |
|---|---|
| Divya Sree | 92.5 |
| Priya Sharma | 88.0 |
| Anitha Reddy | 86.33 |

### Q5 - Students who have no marks yet
```sql
SELECT s.student_id, s.student_name
FROM studentdb_ms2.students s
WHERE NOT EXISTS (SELECT 1 FROM marksdb_ms2.marks m WHERE m.student_id = s.student_id)
ORDER BY s.student_id;
```
Verified result on the sample data:

| student_id | student_name |
|---|---|
| *(no rows)* | |

### Q6 - Student count and average marks per department
```sql
SELECT d.name AS department,
       COUNT(DISTINCT s.student_id) AS students,
       ROUND(AVG(m.marks), 2) AS avg_marks
FROM studentdb_ms2.departments d
JOIN studentdb_ms2.students s ON s.department_id = d.department_id
LEFT JOIN marksdb_ms2.marks m ON m.student_id = s.student_id
GROUP BY d.department_id, d.name
ORDER BY avg_marks DESC;
```
Verified result on the sample data:

| department | students | avg_marks |
|---|---|---|
| CSE | 3 | 88.57 |
| ECE | 2 | 75.0 |
| IT | 1 | 65.0 |

### Q7 - Grade distribution (same rules as the Marks Service)
```sql
SELECT CASE WHEN marks >= 90 THEN 'A+' WHEN marks >= 80 THEN 'A' WHEN marks >= 70 THEN 'B'
            WHEN marks >= 60 THEN 'C' WHEN marks >= 50 THEN 'D' ELSE 'F' END AS grade,
       COUNT(*) AS total
FROM marksdb_ms2.marks
GROUP BY grade
ORDER BY grade;
```
Verified result on the sample data:

| grade | total |
|---|---|
| A | 2 |
| A+ | 4 |
| B | 3 |
| C | 1 |


Q5 after adding a student without marks (`student_id` 7): returns `(7, New Student)`, so the query works.

---

## Exercise 4 - GenAI reviews a Spring Boot service class

**Class reviewed:** `MarksService` of the Marks Service (Day 9 version, the one that calls the Student and Course services through Feign).

**Prompt used**
> Review this Spring Boot service class. Look for bugs, concurrency problems, performance problems, error handling, duplicated code and testability. For every finding give the severity, the reason and a fix.

**Findings**

| # | Finding | Severity | Action |
|---|---|---|---|
| 1 | **Race condition in the duplicate check.** `existsByStudentIdAndCourseId` followed by `save` is not atomic: two simultaneous requests both pass the check, the second hits the unique constraint and the user gets a 500. | High | **Fixed** in Day 13: the `save` is wrapped, and `DataIntegrityViolationException` is translated to `DuplicateResourceException` (409). The DB constraint stays the real guard. |
| 2 | **Grade rules duplicated** in two places, so they can drift apart. | Medium | **Fixed**: extracted to `util/GradeCalculator`, covered by a parameterized boundary test (90, 89.99, 80, ...). |
| 3 | **`@Transactional` on a method called from the same class does nothing** (Spring applies it through a proxy; a self-call bypasses it). | Medium | Already corrected earlier: the annotation was removed from the internal `save`, the repository call is transactional by itself. |
| 4 | **N+1 remote calls in `getReport`:** one HTTP call to the Course Service for every mark. A student with 8 subjects costs 9 calls. | Medium | Recommended: a batch endpoint `GET /courses?ids=1,2,3` in the Course Service, or caching course names. Not changed, because it needs an API change in another service. |
| 5 | **No circuit breaker or timeout on the Feign calls** (the Student Service has one since Day 11). When Student or Course Service is slow, Marks requests hang until the timeout, then fail with 503. | Medium | Recommended: same pattern as `CourseGateway` (Day 11) with a fallback. |
| 6 | **Unbounded lists:** `getAll`, `getByStudent`, `getByCourse` return every row. | Low | Recommended: `Pageable` and `Page<MarksResponse>` (as in Day 3). |
| 7 | Average rounded with `Math.round(x * 100) / 100.0`. Fine for display; for exact decimal values `BigDecimal` is safer. | Low | Noted, no change. |
| 8 | Business actions are not logged (who added which marks). | Low | Recommended: `log.info` with the ids in `add` and `updateMarks`. |

**Checked against the code:** every finding points to a concrete place in `MarksService` (#1 the `existsBy...` + `save` pair, #2 the two grade methods, #3 the earlier `@Transactional` on an internal method, #4 the `map` over the marks in `getReport`). Review each AI suggestion before accepting it: for example, adding `@Transactional` to a private method called from the same class would look right but has no effect. To see #1 yourself, send two identical `POST /api/marks` requests at the same moment (two Postman tabs, or a small script) against the old code: one can fail with a 500; with the fix both give a clean 201/409.

---

## JUnit and Mockito tests (part of the mini project)
Run `mvn test` inside `student-service` and `marks-service`: **26 test cases** in total (Student Service 6, Marks Service 7 + 13 parameterized grade cases), none of which needs MySQL, Kafka or Eureka.

| Test class | What it proves |
|---|---|
| `StudentServiceTest` | registering a student saves it and publishes the Kafka event; duplicate e-mail and unknown department publish nothing; not-found; courses with the Course Service up and with the fallback |
| `MarksServiceTest` | marks saved with the right grade; duplicate, unknown student, unknown course (Feign 404 mapped to 404); report average and grade; empty report; update of unknown id |
| `GradeCalculatorTest` | 12 boundary values of the grading rules |
