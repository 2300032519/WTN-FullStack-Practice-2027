# Day 02 - Spring Data JPA and Database Connectivity

**Concepts:** Spring Data JPA, MySQL, Entity, JpaRepository, derived query methods.

## What changed from Day 1
The in-memory list is replaced by a MySQL database (`studentdb`). The `Student`
class is now a JPA `@Entity` mapped to the `students` table, and
`StudentRepository` handles all database access.

## Setup
1. Install and start MySQL (port 3306).
2. Set your MySQL password as an environment variable (do not hard-code it):
   - Windows (PowerShell): `$env:DB_PASSWORD="your_password"`
   - Linux/Mac: `export DB_PASSWORD=your_password`
   - (Username defaults to `root`; override with `DB_USERNAME`.)
3. The `studentdb` database is created automatically
   (`createDatabaseIfNotExist=true`). You can also create it manually:
   `CREATE DATABASE studentdb;`
4. Run: `mvn spring-boot:run`

## Endpoints
| Method | URL | Description |
|---|---|---|
| GET | /students | All students (`findAll`) |
| GET | /students/{id} | One student (`findById`), 404 if missing |
| POST | /students | Create (`save`), 201 |
| PUT | /students/{id} | Update (`save`), 404 if missing |
| DELETE | /students/{id} | Delete (`deleteById`), 204 |
| GET | /students/department/{dept} | `findByDepartment` |
| GET | /students/name/{name} | `findByStudentName` |
| GET | /students/marks/greater-than/{marks} | `findByMarksGreaterThan` |

## Verify in MySQL (Exercise 3)
Run `sql/verify.sql` in MySQL Workbench / CLI and take a screenshot of the
`SELECT * FROM students;` result. Save all screenshots in `screenshots/`.

## Key concepts
- `@Entity` + `@Table`: maps the class to a table. `@Id` + `@GeneratedValue(IDENTITY)`: auto-increment primary key.
- `JpaRepository<Student, Long>` gives `save`, `findAll`, `findById`, `deleteById` with no code written.
- Derived queries: Spring Data builds SQL from the method name (`findByMarksGreaterThan` -> `WHERE marks > ?`).
- `spring.jpa.hibernate.ddl-auto=update` creates/updates the table from the entity.
- `spring.jpa.show-sql=true` prints the generated SQL in the console.
- Hibernate is the JPA implementation; JPA is the specification.
