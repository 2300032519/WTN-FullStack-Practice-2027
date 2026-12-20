# Day 05 - Spring Testing and Mocking

**Concepts:** JUnit 5, Mockito, MockMvc, unit vs integration tests.

## What changed from Day 4
The application code is unchanged. This day adds tests under `src/test/java`:

| Test class | Type | What it tests | Tests |
|---|---|---|---|
| `service/StudentServiceTest` | Unit test (JUnit + Mockito) | `StudentService` logic with mocked repositories | 10 |
| `controller/StudentControllerIntegrationTest` | Integration test (`@WebMvcTest` + MockMvc) | REST endpoints, JSON, validation, error responses | 12 |

**Total: 22 tests.** None of them needs MySQL, so they run anywhere.
(The old context-loading test from earlier days was removed because it required a running database.)

## Run the tests
```bash
mvn test
```
Expected: `Tests run: 22, Failures: 0, Errors: 0` and `BUILD SUCCESS`.
In IntelliJ: right-click `src/test/java` -> Run 'All Tests' (green ticks make a good screenshot).

## Exercise 1 and 2 - JUnit tests for StudentService
| Requirement | Test method(s) |
|---|---|
| Student creation | `createStudent_success`, `createStudent_duplicateEmail`, `createStudent_invalidMarks` |
| Student retrieval | `getStudentById_found`, `getAllStudents` |
| Student not found | `getStudentById_notFound` |
| Student deletion | `deleteStudent_success`, `deleteStudent_notFound` |
| Extra | `updateMarks_valid`, `updateStudent_emailBelongsToAnotherStudent` |

Each test follows Arrange (set up mocks) -> Act (call the service) -> Assert (check the result).

## Exercise 3 - Mockito
| Feature | Meaning |
|---|---|
| `@Mock` | creates a fake repository that does nothing by itself |
| `@InjectMocks` | builds the real `StudentService` and injects the mocks into it |
| `when(...).thenReturn(...)` | tells a mock what to return for a given call |
| `thenThrow(...)` / `doThrow(...)` | makes a mock throw an exception |
| `verify(mock).method()` | checks the method was called (`times(n)`, `never()` for counts) |
| `@ExtendWith(MockitoExtension.class)` | activates Mockito in JUnit 5 |

## Exercise 4 - Integration tests with MockMvc
- `@WebMvcTest(StudentController.class)` loads only the web layer: controller, JSON conversion,
  `@Valid` validation and `GlobalExceptionHandler`. No database, no full server.
- `MockMvc` sends HTTP-style requests (`get`, `post`, `put`, `patch`, `delete`) and checks the status and JSON with `jsonPath`.
- `@MockitoBean` puts a Mockito mock of the service/repository into the Spring context.
  (In Spring Boot 3.3 and older this annotation was called `@MockBean`.)

## Unit test vs integration test
- **Unit test:** one class alone, dependencies mocked (`StudentServiceTest`).
- **Integration test:** several parts working together (controller + validation + exception handler + JSON).
