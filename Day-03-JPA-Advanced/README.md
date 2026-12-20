# Day 03 - Spring Data JPA Advanced Operations

**Concepts:** Pagination, sorting, entity relationships, JPQL.

## Before you run (important)
Day 2 created a `students` table with a different shape. Start clean:
```sql
DROP DATABASE IF EXISTS studentdb;
```
The app recreates `studentdb` and all tables automatically, then loads sample data
(3 departments, 4 courses, 8 students) through `DataLoader`.
Set `DB_PASSWORD` as in Day 2, then run `mvn spring-boot:run`.

## Entity relationships
```
Student --(1:1)--> Address                 students.address_id -> address
Student --(N:1)--> Department              students.department_id -> departments
Student <--(N:M)--> Course                 join table student_course
```
| Relationship | Annotation | Where the foreign key lives |
|---|---|---|
| Student - Address (One-to-One) | `@OneToOne(cascade = ALL)` + `@JoinColumn` | `students.address_id` |
| Department - Students (One-to-Many) | `@OneToMany(mappedBy = "department")` | `students.department_id` |
| Students - Courses (Many-to-Many) | `@ManyToMany` + `@JoinTable` | table `student_course` |

`@JsonIgnore` on `Department.students` and `Course.students` prevents infinite
JSON recursion (student -> department -> students -> ...).

## Endpoints
**Pagination and sorting**
- `GET /students/page?page=0&size=3` (params: `sortBy`, `direction`)
- `GET /students/sorted/name?direction=asc`
- `GET /students/sorted/marks?direction=desc`
- `GET /students/page/department/CSE?page=0&size=2`

**Relationships**
- `POST /students?departmentId=1` (body may contain a nested `address`)
- `PUT /students/{id}/department/{departmentId}`
- `POST /students/{id}/courses/{courseId}`
- `GET /departments/{id}/students`, `GET /courses/{id}/students`
- `POST /departments`, `POST /courses`, `GET /departments`, `GET /courses`

**JPQL**
- `GET /students/jpql/marks-range?min=70&max=90`
- `GET /students/jpql/course/Java%20Programming`
- `GET /students/jpql/average-marks`
- `GET /students/jpql/count-by-department`

**CRUD and Day 2 queries:** `/students`, `/students/{id}`, `/students/department/{name}`,
`/students/name/{name}`, `/students/marks/greater-than/{marks}`.

## Testing
Import `postman/Day03-JPA-Advanced.postman_collection.json` (grouped in 4 folders).
Run `sql/verify.sql` in MySQL Workbench. Save screenshots in `screenshots/`.

## Key concepts
- `Pageable` / `PageRequest.of(page, size, sort)`: the repository returns a `Page` with content, total elements and total pages.
- `Sort.by("marks").descending()` sorts in the database (`ORDER BY`).
- `mappedBy` marks the inverse side; the other side owns the foreign key.
- `cascade = ALL` makes saving a student save its address too.
- JPQL queries entities and fields (`FROM Student s WHERE s.marks ...`), not tables and columns, so it is database independent.
- `findByDepartment_Name` navigates into the related entity (`department.name`).
