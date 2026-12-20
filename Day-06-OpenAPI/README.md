# Day 06 - API Documentation using OpenAPI (Springdoc)

**Concepts:** OpenAPI 3, Springdoc, Swagger UI, API annotations.

## What changed from Day 5
- New dependency `springdoc-openapi-starter-webmvc-ui` (2.8.9) in `pom.xml`. It scans the controllers at startup and builds the OpenAPI document automatically.
- `config/OpenApiConfig` sets the API title, version, description, contact and server.
- Controllers and entities are annotated with documentation (`@Tag`, `@Operation`, `@ApiResponse`, `@Parameter`, `@Schema`).
- Pagination endpoints now return `PagedModel<Student>` (same JSON as before) so the documented schema matches the real response.
- `GlobalExceptionHandler` is limited to `com.wipro.student.controller`, so it never intercepts Springdoc's own endpoints.
- The Day 5 tests are unchanged and still pass without MySQL (`mvn test`).

## Run
Set `DB_PASSWORD` as before, then `mvn spring-boot:run`.

| What | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

## Exercise 2 - APIs documented
| Method | Endpoints |
|---|---|
| GET | `/students`, `/students/{id}`, `/students/page`, `/students/sorted/name`, `/students/sorted/marks`, `/students/department/{name}`, `/students/jpql/...`, `/departments`, `/courses` |
| POST | `/students`, `/students/{studentId}/courses/{courseId}`, `/departments`, `/courses` |
| PUT / PATCH | `/students/{id}`, `/students/{studentId}/department/{departmentId}`, `/students/{id}/marks` |
| DELETE | `/students/{id}` |

## Exercise 3 - What is described
| Feature | Annotation |
|---|---|
| Group of endpoints | `@Tag` on the controller |
| Summary and description of an endpoint | `@Operation` |
| Response codes (200, 201, 204, 400, 404, 409, 500) | `@ApiResponse` |
| Request parameters with examples | `@Parameter` |
| Request/response models | `@Schema` on `Student`, `ErrorResponse`, etc. |
| Validation rules in the schema | picked up automatically from `@NotBlank`, `@Email`, `@DecimalMin/@DecimalMax` |

## Exercise 4 - Try it in Swagger UI (take these screenshots)
1. The Swagger UI home page showing the title and all groups (Students, Departments, Courses).
2. `GET /students` -> **Try it out** -> **Execute** (200 with the sample data).
3. `GET /students/{id}` with id `999` (404 with the error JSON).
4. `POST /students` -> edit the example body -> Execute (201).
5. `POST /students` with marks `150` (400 with `fieldErrors`).
6. `PUT /students/{id}` and `DELETE /students/{id}` (200 and 204).
7. The **Schemas** section at the bottom (Student, ErrorResponse) and the `/v3/api-docs` JSON.

Save them in `screenshots/`.

## Key concepts
- OpenAPI is a language-independent specification for describing REST APIs; Swagger UI is a web page that renders it and lets you call the API.
- Springdoc reads Spring MVC annotations (`@GetMapping`, `@RequestBody`, ...) and Bean Validation annotations, so much of the documentation is generated for free; the `io.swagger` annotations add descriptions and examples.
- The documentation always stays in sync with the code, unlike a hand-written document.
