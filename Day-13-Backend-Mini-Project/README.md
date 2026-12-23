# Day 13 - GenAI and Backend Evaluation: Backend Mini Project

**Student Management Microservices Application** - the complete backend of Days 8-12 in one runnable folder.

![Architecture](docs/architecture.png)

## Mini-project checklist
| Required component | Where |
|---|---|
| Student Registration Service | `student-service/` (port 8085) |
| Course Management Service | `course-service/` (port 8086) |
| Marks Management Service | `marks-service/` (port 8087) |
| Eureka Server | `eureka-server/` (8761) |
| API Gateway | `api-gateway/` (8090) |
| Resilience4J | circuit breaker + fallback in `student-service` (`CourseGateway`), Day 11 |
| Kafka integration | `student-events` topic: producer in `student-service`, consumer in `marks-service`, Day 12; broker in `docker-compose.yml` |
| MySQL database | one database per service: `studentdb_ms2`, `coursedb_ms2`, `marksdb_ms2` |
| Swagger API documentation | `http://localhost:<port>/swagger-ui.html` of each service |
| JUnit and Mockito testing | `src/test` in `student-service` and `marks-service` (26 test cases) |

| Submission item | File |
|---|---|
| Source code | the five project folders |
| GitHub repository | this repository |
| Postman collection | `postman/Backend-Mini-Project.postman_collection.json` (all calls go through the gateway, port 8090) |
| Database scripts | `sql/schema.sql`, `sql/sample-data.sql`, `sql/queries.sql` |
| Architecture diagram | `docs/architecture.png` and `docs/architecture.svg` |
| GenAI exercises 1-4 | `docs/GENAI_LOG.md` |

## Ports
| Component | Port |
|---|---|
| Eureka Server | 8761 |
| Student Service | 8085 |
| Course Service | 8086 |
| Marks Service | 8087 |
| API Gateway | 8090 |
| Kafka | 9092 |
| MySQL | 3306 |

## Run everything
Set the MySQL password once per terminal (PowerShell: `$env:DB_PASSWORD="your_password"`), then:
```bash
docker compose up -d                          # Kafka
cd eureka-server   && mvn spring-boot:run     # 1. registry
cd student-service && mvn spring-boot:run     # 2.
cd course-service  && mvn spring-boot:run     # 3.
cd marks-service   && mvn spring-boot:run     # 4.
cd api-gateway     && mvn spring-boot:run     # 5. entry point
```
Wait about 15 seconds so that every service has registered and the gateway knows them. The services load the sample data themselves.

## Verify
1. Eureka dashboard http://localhost:8761: Student, Course, Marks and API-Gateway are UP.
2. Run the Postman collection (Collection Runner). Take a screenshot of the results.
3. `GET http://localhost:8090/api/marks/student/1/report`: one URL, three services (Feign) behind it.
4. Register a student with `POST http://localhost:8090/api/students` and read `GET http://localhost:8090/api/marks/registered-students`: the event travelled through Kafka.
5. Stop the Course Service and call `GET http://localhost:8090/api/students/1/courses` several times: fallback response, then `GET http://localhost:8085/actuator/circuitbreakers` shows `OPEN`.
6. `mvn test` in `student-service` and in `marks-service`: all green.
7. Run `sql/queries.sql` in MySQL Workbench and compare with the results in `docs/GENAI_LOG.md`.
8. Take the screenshots into `screenshots/`.

## What was added to the earlier days
- Gateway on port **8090** and the services on 8085/8086/8087, as used on your machine.
- Marks Service: `GradeCalculator` extracted and the duplicate-marks race condition handled (code review, see the GenAI log).
- JUnit 5 + Mockito unit tests for the Student and Marks services.
- `sql/` scripts, the Postman collection for the whole system, and the architecture diagram.

## Possible improvements (not required)
Per-service Docker images and a full `docker-compose`, JWT security at the gateway, a transactional outbox for Kafka events, centralized configuration, distributed tracing.
