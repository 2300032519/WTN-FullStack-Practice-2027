# Backend for Day 22 (and Day 23)

The complete Day 13 backend (Eureka, API Gateway on **8090**, Student 8085, Course 8086, Marks 8087, Kafka in `docker-compose.yml`)
with the changes the React exercises need. **Run the backend from this folder instead of Day 13** (the same databases `studentdb_ms2`, `coursedb_ms2`, `marksdb_ms2` are used, so your data is kept).

## What is new
| Change | Where | Why |
|---|---|---|
| `GET /students/search?q=text` | `StudentController`, `StudentService.search`, `StudentRepository` (`findBy...ContainingIgnoreCase`) | Student Search from React: name or email contains the text, empty text = everybody |
| `DELETE /students/{id}` (204, or 404) | `StudentController`, `StudentService.delete` | Student Delete from React |
| Event `STUDENT_DELETED` on the topic `student-events` | `StudentService.delete` publishes it after the commit | the marks of a student live in the Marks Service's database, so that service must be told |
| Marks Service removes the marks and the marks sheet of a deleted student | `StudentEventConsumer` -> `RegisteredStudentService.closeMarksSheet` | no orphan data in another service's database |
| 4 + 3 new unit tests | `StudentServiceTest`, `RegisteredStudentServiceTest` | delete publishes the event, unknown id, search trims and finds, blank search; marks sheet closing and idempotent opening |

Delete works even when Kafka is down (the student is deleted; the event is lost, so the old marks stay: the known limitation of this simple design, solved in real systems with a transactional outbox).

## Run
```bash
docker compose up -d                          # Kafka (needed for the delete event)
cd eureka-server   && mvn spring-boot:run     # 8761
cd student-service && mvn spring-boot:run     # 8085
cd course-service  && mvn spring-boot:run     # 8086
cd marks-service   && mvn spring-boot:run     # 8087
cd api-gateway     && mvn spring-boot:run     # 8090
```
Set `DB_PASSWORD` first. Test the new endpoints with `postman/Day22-New-Endpoints.postman_collection.json` (through the gateway, port 8090). `mvn test` in `student-service` and `marks-service` runs the unit tests.
