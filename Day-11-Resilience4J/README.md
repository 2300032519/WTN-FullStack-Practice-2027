# Day 11 - Fault Tolerance with Resilience4J (Circuit Breaker)

**Concepts:** cascading failure, circuit breaker states, fallback.

## What changed from Day 10
The **Student Service** gets a new endpoint, `GET /students/{id}/courses`: the student plus the courses offered by the student's department. The courses come from the **Course Service** (Feign call). That call is protected by a Resilience4J circuit breaker with a fallback.

```mermaid
graph LR
    Client --> S["student-service :8085"]
    S -- "Feign + @CircuitBreaker(courseService)" --> C["course-service :8086"]
    S -. "fallback when Course Service is down" .-> F["student only + message"]
```
(The other projects are unchanged from Day 9/10; the folder contains them so you can run everything from here. The API Gateway of Day 10 is optional today.)

| Exercise | Where |
|---|---|
| 1. Add Resilience4J to the Student Service | `pom.xml` (`resilience4j-spring-boot3`, `spring-boot-starter-aop`, `spring-boot-starter-actuator`) |
| 2. Circuit breaker, failure threshold, wait duration, fallback | `application.properties` (`resilience4j.circuitbreaker.instances.courseService.*`) and `service/CourseGateway.java` |
| 3. Simulate Course Service failure | stop the Course Service (steps below) |
| 4. Fallback response | `coursesFallback(...)` returns an empty course list and a message |
| 5. Observe the states | `/actuator/circuitbreakers`, `/actuator/circuitbreakerevents`, `/actuator/health` |

## Configuration explained
| Property | Value | Meaning |
|---|---|---|
| `sliding-window-size` | 5 | the last 5 calls are evaluated |
| `minimum-number-of-calls` | 3 | no decision before 3 calls were made |
| `failure-rate-threshold` | 50 | open the circuit when 50% or more of the calls failed |
| `wait-duration-in-open-state` | 10s | stay OPEN for 10 seconds before trying again |
| `permitted-number-of-calls-in-half-open-state` | 2 | 2 trial calls in HALF_OPEN |
| `automatic-transition-from-open-to-half-open-enabled` | true | go to HALF_OPEN by itself after the wait time |
| Feign `connect-timeout` / `read-timeout` | 2 s / 3 s | a slow service counts as a failure quickly |

## Run
Same as Day 10 (set `DB_PASSWORD`; start Eureka first, then Student 8085, Course 8086, Marks 8087):
```bash
cd eureka-server   && mvn spring-boot:run
cd student-service && mvn spring-boot:run
cd course-service  && mvn spring-boot:run
cd marks-service   && mvn spring-boot:run
```

## Test script (take a screenshot at each numbered step)
1. **Everything up.** `GET http://localhost:8085/students/1/courses` returns the student with the CSE courses and `"courseServiceAvailable": true`.
2. `GET http://localhost:8085/actuator/circuitbreakers` shows `courseService` as **CLOSED**.
3. **Stop the Course Service** (Ctrl+C in its terminal). Wait about 10 seconds so Eureka notices.
4. Call `GET /students/1/courses` **4 or 5 times**. The response is now the **fallback**: `"courses": []`, `"courseServiceAvailable": false` and the message *"Course Service is currently unavailable..."*. Note the HTTP status is still **200**, not an error: the user still gets the student data.
5. Check `/actuator/circuitbreakers`: the state is **OPEN**. While it is OPEN, the Student Service does not even try to reach the Course Service (the console shows `CallNotPermittedException` as the cause).
6. Wait 10 seconds: the state becomes **HALF_OPEN**.
7. **Start the Course Service again.** Call `/students/1/courses` every few seconds: after it is registered again, 2 successful calls in HALF_OPEN return the state to **CLOSED**, and the real course list is back. (If a trial call fails first, the circuit goes back to OPEN and the cycle repeats; this is normal.)
8. Open `/actuator/circuitbreakerevents`: the list of events (`ERROR`, `STATE_TRANSITION` CLOSED to OPEN to HALF_OPEN to CLOSED) is a good final screenshot.

`GET /students/1` keeps working throughout, because it does not call the Course Service.

## Viva points
- **What problem does a circuit breaker solve?** When a service is down, callers keep waiting and retrying, threads pile up and the failure spreads (cascading failure). The breaker stops calling a failing service and answers quickly.
- **The three states?** CLOSED (normal), OPEN (calls blocked, fallback used), HALF_OPEN (trial calls decide whether to close again).
- **What is a fallback?** A backup answer used when the call fails or the circuit is open, so the user gets a degraded but useful response.
- **Why a separate `CourseGateway` bean?** `@CircuitBreaker` works through a Spring proxy (AOP); a call from inside the same class would bypass it.
- **Why is the 404 for an unknown student not counted?** That check uses the local database before the protected call.
- Note: Student Service now calls Course Service, and Course Service also calls Student Service (department check). Circular dependencies between services are best avoided in real systems; here it only serves the exercise.
