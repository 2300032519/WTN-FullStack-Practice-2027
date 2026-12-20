# Day 04 - Exception Handling and REST API Validation

**Concepts:** custom exceptions, `@RestControllerAdvice`, `@ExceptionHandler`, Bean Validation (`@Valid`).

## What changed from Day 3
- `StudentController` now calls a real `StudentService` (create, read, update, delete).
- The service throws custom exceptions; `GlobalExceptionHandler` converts them to clean JSON errors.
- `Student` has validation annotations and the controller uses `@Valid`.
- New dependency: `spring-boot-starter-validation`.

## Before you run
Same database as Day 3 (no schema change). Set `DB_PASSWORD`, then `mvn spring-boot:run`.
If the sample data was changed by earlier testing, `DROP DATABASE IF EXISTS studentdb;` gives a clean start.

## Exercise 1 - Custom exceptions (`exception/`)
| Exception | Thrown when | HTTP status |
|---|---|---|
| `StudentNotFoundException` | no student with that id | 404 Not Found |
| `DuplicateStudentException` | email already belongs to another student | 409 Conflict |
| `InvalidMarksException` | marks < 0 or > 100 (service rule) | 400 Bad Request |

## Exercise 2 - Global handling
`GlobalExceptionHandler` (`@RestControllerAdvice`, which is `@ControllerAdvice` + `@ResponseBody`)
has one `@ExceptionHandler` per exception. It also handles validation errors, malformed JSON,
wrong parameter types (`/students/abc`) and unexpected errors (500, details only in the log).

Every error has the same shape (`ErrorResponse`):
```json
{
  "timestamp": "2026-12-20T10:15:30.123",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id: 999",
  "path": "/students/999"
}
```
Validation errors add `fieldErrors`:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/students",
  "fieldErrors": {
    "studentName": "Student name cannot be empty",
    "email": "Email must be a valid email address",
    "marks": "Marks must not be more than 100"
  }
}
```

## Exercise 3 - Validation (`Student` entity + `@Valid`)
| Rule | Annotation |
|---|---|
| Name cannot be empty | `@NotBlank` |
| Email must be valid | `@NotBlank` + `@Email` |
| Marks between 0 and 100 | `@DecimalMin("0.0")` + `@DecimalMax("100.0")` |

`@Valid @RequestBody Student` on the controller triggers these checks. A failure throws
`MethodArgumentNotValidException`, which the handler turns into a 400 with `fieldErrors`.

## Why both `@Valid` and `InvalidMarksException`?
`@Valid` checks request bodies at the controller. The service also checks marks, because
it can be called from other places (other services, tests, `PATCH /students/{id}/marks?marks=`,
which takes a plain request parameter) that skip controller validation.

## Testing
Import `postman/Day04-Exception-Handling.postman_collection.json`. Each request has a test
script for its expected status code, so running the whole collection (Collection Runner)
shows green "Status is ..." tests. Run the requests in order the first time (request 3 creates
`new.student@example.com`, and the last one deletes student 8, so a second run needs a clean database).
Save screenshots of the error responses in `screenshots/`.

## Key concepts
- Throwing unchecked exceptions keeps service code clean; the handler decides the HTTP response.
- Status codes: 404 missing resource, 409 conflict/duplicate, 400 bad input, 500 server fault.
- `@RestControllerAdvice` applies to all controllers, so error handling is not repeated.
- Never expose stack traces to clients; log them instead.
