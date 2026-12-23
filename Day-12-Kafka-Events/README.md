# Day 12 - Event-Driven Microservices using Apache Kafka

**Concepts:** event-driven architecture, producer, consumer, topic, consumer group, asynchronous messaging.

Workflow of the exercise: **Student Registration -> Kafka Producer -> `student-events` topic -> Kafka Consumer -> Marks Service**

```mermaid
graph LR
    C[Client] -- "POST /students" --> S["Student Service :8085<br/>Kafka producer"]
    S -- "StudentRegisteredEvent" --> K[("Kafka<br/>topic student-events")]
    K -- "consumer group marks-service-group" --> M["Marks Service :8087<br/>Kafka consumer"]
    M --> DB[("marksdb_ms2<br/>registered_students")]
```

The services of Day 11 (Eureka, Student with circuit breaker, Course, Marks) are included; Day 12 adds Kafka to the **Student Service (producer)** and the **Marks Service (consumer)**.
The API Gateway of Day 10 is not needed today.

## Exercises
| Exercise | Where |
|---|---|
| 1. Set up Kafka, start the broker | `docker-compose.yml` (or the manual steps below) |
| 2. Topic `student-events` | `config/KafkaTopicConfig.java` creates it on startup (or the command below) |
| 3. Kafka producer | `event/StudentEventPublisher.java` in the Student Service (`KafkaTemplate`) |
| 4. Send a student registration event | `POST /students` -> `StudentService.create` publishes `StudentRegisteredEvent` |
| 5. Kafka consumer | `event/StudentEventConsumer.java` in the Marks Service (`@KafkaListener`) |
| 6. Receive and display the event | the consumer logs it; `GET /marks/registered-students` shows it was stored |
| 7. Integrate Student and Marks services | the whole flow above |

## 1. Start Kafka
**With Docker (recommended):**
```bash
docker compose up -d
docker ps                      # the "kafka" container should be running
```
**Without Docker (Windows):** download Kafka 3.9.x from https://kafka.apache.org/downloads, unzip it, and in that folder run:
```bat
bin\windows\kafka-storage.bat random-uuid
bin\windows\kafka-storage.bat format -t <the-uuid-printed-above> -c config\kraft\server.properties
bin\windows\kafka-server-start.bat config\kraft\server.properties
```
The broker listens on `localhost:9092`.

## 2. Create the topic (optional: the Student Service also creates it by itself)
```bash
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --create --topic student-events --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server localhost:9092
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --describe --topic student-events --bootstrap-server localhost:9092
```
(If the Student Service already started, the topic exists and the create command says so. That is fine.)

## 3. Run the services (set `DB_PASSWORD` first)
```bash
cd eureka-server   && mvn spring-boot:run     # 8761
cd student-service && mvn spring-boot:run     # 8085  (producer)
cd course-service  && mvn spring-boot:run     # 8086
cd marks-service   && mvn spring-boot:run     # 8087  (consumer)
```
Marks Service log on startup shows the consumer joining the group `marks-service-group` and the partition assignment for `student-events-0`.

## 4. Test and screenshots
1. Postman collection `postman/Day12-Kafka.postman_collection.json`, in order:
   - request 1: `GET :8087/marks/registered-students` (empty list);
   - request 2: `POST :8085/students` registers a student;
   - request 3: the same GET now contains the new student.
2. **Student Service console:** `Published STUDENT_REGISTERED for student 7 to topic student-events (partition 0, offset 0)`.
3. **Marks Service console:** `RECEIVED from topic student-events: StudentRegisteredEvent[...]` and `Marks sheet opened for student 7`.
4. See the raw JSON message with the console consumer:
   ```bash
   docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic student-events --from-beginning
   ```
5. **Decoupling proof:** stop the Marks Service, register another student (it still succeeds), start the Marks Service again: it receives the waiting event (`auto-offset-reset=earliest` + its consumer group offset) and the student appears in `registered-students`.
6. **Kafka down:** stop Kafka (`docker compose stop`) and register a student: the registration still succeeds (HTTP 201); the Student Service logs *"Kafka is not reachable"*.

## Design notes (viva)
- **Why events?** The Student Service does not need to know who is interested in new students (today the Marks Service, tomorrow Email or Analytics services): loose coupling and asynchronous processing. A synchronous Feign call would make registration fail when the Marks Service is down.
- **Topic / partition / offset / consumer group:** a topic is a named log; it is split into partitions; each message has an offset; consumers in the same group share the work, and Kafka remembers each group's position.
- **Why the key is `studentId`:** messages with the same key go to the same partition, so events of one student stay in order.
- **Why publish after commit?** `@TransactionalEventListener(AFTER_COMMIT)` makes sure no event is sent for a student that was rolled back.
- **Idempotent consumer:** Kafka guarantees *at-least-once* delivery, so the same event can arrive twice; `openMarksSheet` ignores a student it already knows.
- **JSON, not shared classes:** each service has its own `StudentRegisteredEvent` class; only the JSON field names form the contract (`spring.json.add.type.headers=false`).
- **Known limitation:** if the broker is down at that moment, the event is lost (the registration is still saved). Production systems solve this with the *transactional outbox* pattern.
