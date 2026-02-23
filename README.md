### Java Microservices with RabbitMQ & MongoDB

This repository contains a small, integrated set of Java microservices built with **Spring Boot 3** and **Java 21**, communicating via **RabbitMQ** and persisting data in **MongoDB**.

- **customer-service**: REST API for customer data, persists to MongoDB.
- **customer-relay-service**: Exposes HTTP endpoints and publishes customer messages to RabbitMQ.
- **customer-consumer-service**: Consumes messages from RabbitMQ and processes customer data.

All services are Maven projects and can be run independently.

---

### Project structure

- `customer-service/`
  - Spring Boot service on port **8081**
  - Uses **MongoDB** (URI: `mongodb://mongodb/docker-db`)
  - `compose.yaml` to start a local MongoDB container
- `customer-relay-service/`
  - Spring Boot service (default HTTP port 8080 unless overridden)
  - Publishes/relays messages to RabbitMQ
  - `compose.yaml` to start a local **RabbitMQ** (ports `5672`, `15672`)
- `customer-consumer-service/`
  - Spring Boot service on port **8082**
  - Consumes messages from RabbitMQ using:
    - `spring.rabbitmq.queue=customer-queue`
    - `spring.rabbitmq.exchange=customer-exchange`
    - `spring.rabbitmq.routingkey=customer-routingkey`
  - (Has a `compose.yaml` placeholder for future extensions)

Each service is a standalone Spring Boot application with its own `pom.xml`.

---

### Prerequisites

- **Java**: JDK **21**
- **Maven**: 3.8+ (`mvn -v` to confirm)
- **Docker** & **Docker Compose** (or Docker CLI with compose plugin)

Ensure Docker is running before starting the infrastructure containers.

---

### Running the infrastructure

#### MongoDB for `customer-service`

```bash
cd customer-service
docker compose -f compose.yaml up -d
```

This will start MongoDB on port `27017` and create the `docker-db` database used by `customer-service`.

#### RabbitMQ for relay & consumer services

```bash
cd customer-relay-service
docker compose -f compose.yaml up -d
```

This will start:

- RabbitMQ **broker** on port `5672`
- RabbitMQ **management UI** on port `15672`  
  - User: `guest`  
  - Password: `guest`

The same RabbitMQ configuration is used by both `customer-relay-service` and `customer-consumer-service`.

---

### Running the microservices

From the repository root you can run each service by `cd`-ing into its directory and using Maven:

```bash
# Customer API (MongoDB-backed)
cd customer-service
mvn spring-boot:run

# Relay service (publishes to RabbitMQ)
cd ../customer-relay-service
mvn spring-boot:run

# Consumer service (consumes from RabbitMQ)
cd ../customer-consumer-service
mvn spring-boot:run
```

Default ports:

- `customer-service`: `http://localhost:8081`
- `customer-relay-service`: `http://localhost:8080` (if not overridden)
- `customer-consumer-service`: `http://localhost:8082`

---

### Building & running tests

To build and run tests for a single service:

```bash
cd customer-service           # or customer-relay-service, customer-consumer-service
mvn clean test
```

The services are configured with **JaCoCo** to generate coverage reports during tests (see the `target/site/jacoco` directory inside each module after running tests).

---

### High-level message flow

1. **Client → customer-relay-service**  
   The relay service receives HTTP requests and publishes messages to RabbitMQ (`customer-exchange` / `customer-queue`).

2. **RabbitMQ → customer-consumer-service**  
   The consumer service listens to the same queue and processes the incoming messages.

3. **Customer data & MongoDB**  
   `customer-service` exposes a REST API for working with customer data stored in MongoDB (e.g., creation and retrieval).

Depending on your implementation, the services can be wired together to form an end‑to‑end flow from HTTP request to async processing and persistence.

---

### Notes & next steps

- Adjust application ports, queue names, and connection strings via each service's `application.properties`.
- Extend this README with concrete REST endpoints and example `curl`/Postman requests as the APIs evolve.