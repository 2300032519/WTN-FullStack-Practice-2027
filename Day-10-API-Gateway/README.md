# Day 10 - API Gateway with Spring Cloud Gateway

**Concepts:** API gateway, routing, one entry point for all microservices.

The clients (Postman, React, Angular) no longer need to know three ports. They call **one URL** and the gateway forwards the request.

```mermaid
graph LR
    Client[Postman / React / Angular] --> G[API Gateway :8090]
    G -- "/api/students/**" --> S[student-service :8085]
    G -- "/api/courses/**" --> C[course-service :8086]
    G -- "/api/marks/**" --> M[marks-service :8087]
    G -. looks up instances .-> E[Eureka :8761]
    S -. registers .-> E
    C -. registers .-> E
    M -. registers .-> E
```

| Project | Port | Role |
|---|---|---|
| `eureka-server/` | 8761 | service registry |
| `student-service/` | 8085 | students and departments |
| `course-service/` | 8086 | courses |
| `marks-service/` | 8087 | marks and reports |
| `api-gateway/` | **8090** | single entry point (new in Day 10) |

(8090 is the gateway port because none of your earlier days uses it. If something else on your machine already uses 8090, change `server.port` in `api-gateway/src/main/resources/application.properties` and the Postman variable `baseUrl`.)

## Exercises
| Exercise | Where |
|---|---|
| 1. Create the API Gateway project | `api-gateway/` (Spring Cloud Gateway + Eureka client) |
| 2. Routes | `config/GatewayRoutesConfig.java` |
| 3. Register with Eureka | `eureka.client.service-url.defaultZone` in `application.properties` |
| 4. Route using service discovery | `uri("lb://student-service")` etc. |
| 5. Test access through the gateway | `postman/Day10-Gateway.postman_collection.json` |

## Routes
| Request to the gateway | Forwarded to |
|---|---|
| `/api/students/**` and `/api/departments/**` | `student-service`, path `/students/**` and `/departments/**` |
| `/api/courses/**` | `course-service`, path `/courses/**` |
| `/api/marks/**` | `marks-service`, path `/marks/**` |

`stripPrefix(1)` removes the leading `/api`. `lb://student-service` means: ask Eureka for the instances of `student-service` and load-balance between them. There are no hard-coded service ports in the gateway.

Extras: `RequestLoggingFilter` (a global filter that logs every request and adds the header `X-Served-Through: api-gateway`) and `CorsConfig` (so the React and Angular apps of later days can call the gateway from the browser).

## Run (5 terminals, in this order)
Set `DB_PASSWORD` first (PowerShell: `$env:DB_PASSWORD="your_password"`).
```bash
cd eureka-server   && mvn spring-boot:run     # http://localhost:8761
cd student-service && mvn spring-boot:run     # 8085
cd course-service  && mvn spring-boot:run     # 8086
cd marks-service   && mvn spring-boot:run     # 8087
cd api-gateway     && mvn spring-boot:run     # 8090
```
The services use the same databases as Day 9 (`studentdb_ms2`, `coursedb_ms2`, `marksdb_ms2`) and load the same sample data if they are empty.
Wait ~15 seconds after everything is up so that the gateway has fetched the registry.

## Test and screenshots
1. Eureka dashboard (http://localhost:8761): now four instances, including `API-GATEWAY`.
2. Run the Postman collection (all calls go to port 8090). Screenshot the results, plus `GET /api/marks/student/1/report`: one URL, three services behind it.
3. **Compare** `GET http://localhost:8085/students/1` (direct) with `GET http://localhost:8090/api/students/1` (through the gateway): the same JSON; the gateway response also has the header `X-Served-Through`.
4. **Load balancing through the gateway:** start a second Student Service on another port
   (`cd student-service`, then `mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8092"`), call `/api/students/1` several times and watch the two Student Service consoles take turns.
5. Screenshot the gateway console: one log line per request (`GET /api/students/1 -> 200 OK (12 ms)`).

## Viva points
- **What is an API gateway and why use one?** One entry point for all clients: clients do not need to know every service address, and cross-cutting things (routing, CORS, logging, later security and rate limiting) live in one place.
- **Why `lb://` and not `http://localhost:port`?** The gateway asks Eureka, so instances can move or scale without changing the gateway.
- **Predicate vs filter?** A predicate decides *whether* a route matches (`path(...)`); a filter changes the request or response (`stripPrefix`).
- **Gateway vs service discovery?** Eureka tells *where* services are; the gateway is what clients *call*.
- Spring Cloud Gateway is reactive (WebFlux/Netty), so the gateway project must not include `spring-boot-starter-web`.
