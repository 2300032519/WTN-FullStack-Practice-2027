# Day 07 - Monolithic architecture, dependencies and comparison

## Exercise 1 - The monolith
One Spring Boot application (`student-monolith`, port 8080) with four modules, each a Java package with its own
controller, service, repository and entity, all sharing one MySQL database (`monolithdb`).

| Module | Package | Tables | Endpoints |
|---|---|---|---|
| Department | `com.wipro.monolith.department` | `departments` | `/departments` |
| Student | `com.wipro.monolith.student` | `students` | `/students` |
| Course | `com.wipro.monolith.course` | `courses` | `/courses` |
| Marks | `com.wipro.monolith.marks` | `marks` | `/marks` |

## Exercise 2 - Dependencies between modules
| Module | Depends on | Why | Where in the code |
|---|---|---|---|
| Student | Department | a student must belong to an existing department; the response shows its name | `StudentService` calls `DepartmentService.getById()` |
| Course | Department | a course is offered by an existing department; the response shows its name | `CourseService` calls `DepartmentService.getById()` |
| Marks | Student | marks belong to an existing student | `MarksService` calls `StudentService.getStudent()` |
| Marks | Course | marks belong to an existing course | `MarksService` calls `CourseService.getCourse()` |
| Department | nobody | independent module | - |

```mermaid
graph LR
    Marks --> Student
    Marks --> Course
    Student --> Department
    Course --> Department
```

Observations:
- The dependencies form a **tree with no cycles** (Department is at the bottom). That is what makes the modules easy to separate later.
- Modules store only the **id** of another module's entity (for example `Student.departmentId`), not a JPA relationship. This is deliberate: it is how the data would look if each module had its own database.
- Every dependency is a plain Java method call inside one JVM. In the microservices days each of these calls becomes an HTTP request (RestTemplate/Feign) to another service.
- Delete endpoints are intentionally left out: deleting a department or student would leave orphan rows in other modules. In a monolith one database transaction can handle this; across microservices it needs extra design.

## Exercise 3 - Architecture diagram
![Monolithic architecture](monolith-architecture.svg)

Reading the diagram: a client sends HTTP requests to a controller; the controller calls its service; the service uses its
repository to reach the single database. Red arrows are the cross-module dependencies from the table above.

## Exercise 4 - Monolithic vs microservices architecture

**Monolithic architecture:** the whole application is built, deployed and run as a single unit. All modules run in the same
process and usually share one database.

**Microservices architecture:** the application is split into small, independent services. Each service has one business
responsibility, runs in its own process, can be deployed on its own, and owns its own database. Services talk to each other
over the network (REST, messaging).

| Aspect | Monolith | Microservices |
|---|---|---|
| Structure | One codebase, one application | Many small services, each its own project |
| Deployment | Deploy everything together, even for a small change | Deploy each service independently |
| Scaling | Scale the whole application | Scale only the busy service (for example Marks) |
| Database | One shared database | Database (or schema) per service |
| Communication | In-process method calls (fast) | Network calls: REST/Feign, messaging (slower, can fail) |
| Technology | One technology stack | Each service can use a different stack |
| Fault isolation | A crash or memory leak can bring everything down | A failing service affects only its own features (with circuit breakers) |
| Transactions | Simple: one database transaction | Hard: needs sagas / eventual consistency |
| Testing and debugging | Easy to run and debug locally | Harder: many services, distributed tracing needed |
| Team organisation | One big team on one codebase | Small teams own separate services |
| Operational complexity | Low | High: service discovery, API gateway, monitoring, CI/CD per service |
| Best for | Small applications, early stage, small teams | Large, fast-changing systems with many teams and different scaling needs |

**Limits of the monolith:** it grows hard to understand, one small change needs a full redeploy, the whole application scales
as one block, and one bug can bring everything down.

**Costs of microservices:** network failures, distributed transactions, more infrastructure, harder debugging. Microservices
are not always better; they are a trade-off.

**What comes next (Days 8-13):** we split this monolith into independent Spring Boot services (Student 8081, Course 8082,
Marks 8083), give each its own database, replace the in-process calls above with REST calls, and add service discovery
(Eureka), an API gateway, circuit breakers and Kafka.
