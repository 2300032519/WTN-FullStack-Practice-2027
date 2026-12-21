# Day 09 - Netflix OSS and Spring Cloud: Eureka, OpenFeign, LoadBalancer

**Concepts:** service discovery, Eureka, OpenFeign, client-side load balancing.

Day 8's three services now **register with a Eureka server and call each other by service name**.

```mermaid
graph TD
    E[Eureka Server :8761]
    S[student-service :8085]
    C[course-service :8086]
    M[marks-service :8087]
    S -. registers .-> E
    C -. registers .-> E
    M -. registers .-> E
    M -- Feign: student-service --> S
    M -- Feign: course-service --> C
    C -- Feign: student-service --> S
```

| Project | Port | New in Day 9 |
|---|---|---|
| `eureka-server/` | 8761 | `@EnableEurekaServer`, dashboard |
| `student-service/` | 8085 | Eureka client (registers as `STUDENT-SERVICE`) |
| `course-service/` | 8086 | Eureka client + Feign client to the Student Service (checks the department, shows `departmentName`) |
| `marks-service/` | 8087 | Eureka client + Feign clients to the Student and Course services (validates ids, builds the student report) |

These projects use their own databases (`studentdb_ms2`, `coursedb_ms2`, `marksdb_ms2`), so Day 8 test data does not interfere.

## Exercises
| Exercise | Where |
|---|---|
| 1. Eureka Discovery Server | `eureka-server/` |
| 2-4. Register Student / Course / Marks services | `eureka-client` dependency + `eureka.client.service-url.defaultZone` in each `application.properties` |
| 5. Verify in the dashboard | http://localhost:8761 |
| 6. OpenFeign + Spring Cloud LoadBalancer | `client/` packages in course-service and marks-service |

## Run (start Eureka first, 4 terminals)
Set `DB_PASSWORD` as before, then:
```bash
cd eureka-server   && mvn spring-boot:run    # http://localhost:8761
cd student-service && mvn spring-boot:run    # 8085
cd course-service  && mvn spring-boot:run    # 8086
cd marks-service   && mvn spring-boot:run    # 8087
```
Wait about 30 seconds after starting before the first call between services: instances register quickly, but each client caches the registry and refreshes it every 30 seconds.
(Before that you may get a `503` saying the service is unavailable. That is normal, just retry.)

## How it works
```java
@FeignClient(name = "student-service")          // the name in Eureka, no host or port
public interface StudentClient {
    @GetMapping("/students/{id}")
    StudentDto getStudent(@PathVariable("id") Long id);
}
```
1. You call `studentClient.getStudent(1)` like a normal Java method.
2. Spring Cloud **LoadBalancer** asks Eureka for the instances of `student-service` and picks one (round-robin).
3. **OpenFeign** sends the HTTP request to that instance and converts the JSON to `StudentDto`.

## Test (Exercises 5 and 6)
1. Open http://localhost:8761 and screenshot the **Instances currently registered** table with the three services UP.
2. Import both collections from `postman/`:
   - `GET http://localhost:8087/marks/student/1/report` returns a report built from **three services** (student name from 8085, course names from 8086, marks from 8087). Screenshot it.
   - `POST /marks` with student 99 or course 99 now returns **404** (it was accepted on Day 8). `POST /courses` with department 99 also returns 404.
3. **Watch the load balancer:** start a second Student Service instance while the first still runs:
   ```bash
   cd student-service
   mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8092"
   ```
   The dashboard now shows two `STUDENT-SERVICE` instances (ports 8085 and 8092). Call the report URL several times (wait ~30 s for the registry refresh). The log of each Student Service instance prints
   `GET /students/1 handled by the instance running on port ...`: the requests alternate between 8085 and 8092. Screenshot both consoles.
4. **Failure case:** stop all Student Service instances and call the report again. You get a clean `503` JSON error instead of a stack trace (Day 11 adds circuit breaker and fallback for this).

## Viva points
- What is service discovery and why do we need it? Instances start, stop and change ports all the time; services find each other by name through a registry instead of hard-coded URLs.
- Eureka server vs Eureka client? The server holds the registry; each service is a client that registers itself and fetches the registry.
- Feign vs RestTemplate? Feign is declarative: you write an interface and Spring generates the HTTP code.
- What does LoadBalancer do? Client-side load balancing: the caller chooses one of the registered instances (round-robin by default).
- Why does `Marks` validate ids through Feign?** The student and course tables are in other services' databases, so the only way to check them is to ask those services.