# Home Energy Tracker

A microservices-based home energy monitoring system that collects device
energy readings, stores time-series data, sends alerts when usage
exceeds user-defined thresholds, and generates AI-powered energy-saving
recommendations.

> This README explains the project from the perspective of a developer
> who is new to microservices and has some familiarity with Java and
> Spring Boot.

**Repository:** [Home Energy
Tracker](https://github.com/AbdelrahmanBadr7422/home-energy-tracker)\
**Learning reference:** This project is based on the [LeetJourney Home
Energy Tracker](https://github.com/leetjourney/home-energy-tracker)
playlist and original repository.

## Table of Contents

1.  [Project Overview](#1-project-overview)
2.  [Core Concepts](#2-core-concepts)
3.  [Architecture Overview](#3-architecture-overview)
4.  [Running the Project](#4-running-the-project)
5.  [Microservices](#5-microservices)
6.  [End-to-End Data Flow](#6-end-to-end-data-flow)
7.  [Security and Resilience](#7-security-and-resilience)
8.  [Monitoring and Observability](#8-monitoring-and-observability)
9.  [Testing](#9-testing)
10. [API Documentation and
    AGENTS.md](#10-api-documentation-and-agentsmd)
11. [Known Limitations and Potential
    Improvements](#11-known-limitations-and-potential-improvements)
12. [Interview Questions](#12-interview-questions)

------------------------------------------------------------------------

## 1. Project Overview

Imagine having several smart devices at home, such as an air
conditioner, a light, or a security camera. Each device periodically
sends information about its energy consumption.

The system is designed to:

-   Manage users and their registered devices.
-   Receive energy readings and store them.
-   Send email notifications when a user's energy consumption exceeds a
    configured threshold.
-   Generate AI-powered recommendations to help users reduce their
    electricity consumption.

**Power vs. energy:** Watts (W) measure power, while kilowatt-hours
(kWh) measure energy. For example, a device rated at 1.2 kW that runs
for one hour consumes 1.2 kWh.

### Design assumptions

The following figures are design assumptions, not results from a load
test:

Metric                                                  Assumption
  ----------------------- ------------------------------------------
Active users                                               500,000
Devices per user                                                 5
Total devices                                          2.5 million
Reading frequency                       Once per minute per device
Incoming reading rate     Approximately 41,000 readings per second
Daily readings                           Approximately 3.6 billion

These assumptions explain the choice of Apache Kafka for asynchronous
message processing and InfluxDB for time-series data storage. They do
**not** mean that the current implementation has been proven to handle
this traffic.

## 2. Core Concepts

-   **Microservices:** Instead of building one large application, the
    system is split into smaller services. Each service has a specific
    responsibility and usually runs on its own port. This can improve
    separation of responsibilities, but it also makes deployment,
    communication, and monitoring more complex.
-   **REST (synchronous communication):** One service sends a request to
    another service and waits for its response.
-   **Kafka (asynchronous communication):** A service publishes a
    message to a Kafka **topic** and continues its work without waiting
    for a consumer to process it. The sender is called a **producer**,
    and the service that reads the message is called a **consumer**.
-   **Docker Compose:** A way to define and run the infrastructure and
    supporting services together using a single configuration.
-   **DTO (Data Transfer Object):** An object used to transfer data
    between application boundaries, rather than exposing database
    entities directly.

## 3. Architecture Overview

``` mermaid
flowchart LR
    C[Client] --> G[API Gateway :9000]
    G --> U[User Service :8080]
    G --> D[Device Service :8081]
    G --> I[Ingestion Service :8082]
    G --> N[Insight Service :8085]
    I -->|energy-usage| K[(Kafka)]
    K --> S[Usage Service :8083]
    S --> F[(InfluxDB)]
    S -->|energy-alerts| K
    K --> A[Alert Service :8084]
    A --> M[Email / Mailpit]
    U --> DB[(MySQL)]
    D --> DB
    A --> DB
    N --> S
    S --> U
    S --> D
    N --> O[Ollama]
```

### Infrastructure and local endpoints

  -------------------------------------------------------------------------
Component               Purpose                 Local endpoint / port
  ----------------------- ----------------------- -------------------------
MySQL                   Stores users, devices,  `3307`
and alert history

Kafka                   Transfers energy        `9094`
readings and alert      
messages

Kafka UI                Allows you to inspect   `http://localhost:8070`
Kafka messages

InfluxDB                Stores energy readings  `http://localhost:8072`
with timestamps

Mailpit                 Captures test emails    `http://localhost:8025`
locally

Keycloak                Handles authentication  `http://localhost:8091`
and token issuing

Prometheus              Collects application    `http://localhost:9090`
metrics

Grafana                 Visualizes metrics in   `http://localhost:3000`
dashboards
  -------------------------------------------------------------------------

## 4. Running the Project

### Prerequisites

-   Java 25
-   Docker

### Start the infrastructure

From the project root, run:

``` bash
docker compose up -d
```

### Start the microservices

For example:

``` bash
cd user-service
./mvnw spring-boot:run
```

Repeat the Spring Boot command for each service, using a separate
terminal for each one. Start with `user-service` because it contains the
Flyway migration files that create the database tables.

On Windows, use the Maven wrapper command appropriate for your shell,
such as `mvnw.cmd spring-boot:run`.

### Insight Service requirement

The `insight-service` requires Ollama to be installed locally. Pull the
configured model with:

``` bash
ollama pull deepseek-coder
```

## 5. Microservices

### 5.1 User Service

The User Service provides basic CRUD operations for users through:

``` text
/api/v1/user
```

Each user has two relevant settings:

-   `alerting`: whether the user wants to receive energy alerts.
-   `energyAlertingThreshold`: the energy-consumption threshold used to
    trigger alerts.

The service follows the familiar Spring layered structure:

1.  **Controller:** Receives HTTP requests.
2.  **Service:** Contains the business logic.
3.  **Repository:** Uses Spring Data JPA to communicate with the
    database.

#### Database migrations with Flyway

Instead of creating or changing database tables manually, Flyway uses
versioned SQL migration files, such as `V1__user_table.sql`, followed by
`V2`, and so on. It applies migrations in order and records which ones
have already been executed.

An already-applied migration should not be edited. Doing so can cause
the application to fail during startup because Flyway validates
migration history.

Hibernate is not responsible for automatically changing the schema here;
`ddl-auto` is configured to use `validate` or `none`.

#### Aspect-Oriented Programming (AOP)

The `aspect` package contains cross-cutting logic that runs around
method execution without placing that logic directly inside every
method. In this project, AOP is used for logging and measuring execution
time.

**Technology versions:** All services use Spring Boot 4 and Java 25.

### 5.2 Device Service

The Device Service provides CRUD operations for devices through:

``` text
/api/v1/device
```

Each device has:

-   A name.
-   A type, represented by an enum such as `LIGHT` or `CAMERA`.
-   A location.
-   A `userId` identifying its owner.

To retrieve all devices belonging to a specific user:

``` http
GET /api/v1/device/user/{userId}
```

If a device is not found, `@ControllerAdvice` handles the exception and
returns a clear `404 Not Found` response instead of an unexpected
`500 Internal Server Error`.

### 5.3 Ingestion Service

The Ingestion Service has one main responsibility: receive energy
readings and publish them to Kafka.

Example request:

``` http
POST http://localhost:8082/api/v1/ingestion
Content-Type: application/json
```

``` json
{
  "deviceId": 1,
  "energyConsumed": 1.2,
  "timestamp": "2026-01-01T12:00:00Z"
}
```

**Why is ingestion a separate service?**

It keeps the API Gateway and the receiving endpoint lightweight. If
downstream processing is slow, readings can wait in Kafka instead of
forcing incoming HTTP requests to wait for the full processing workflow.

The service also includes a simulator that generates random readings
using concurrent threads instead of relying on physical devices. The
current configuration generates 1,000 requests every 5 seconds.

### 5.4 Usage Service

The Usage Service is at the center of the energy-processing workflow. It
has three main responsibilities:

1.  **Consume readings from Kafka:** A `@KafkaListener` listens to the
    `energy-usage` topic and stores each reading in InfluxDB.

2.  **Calculate usage and trigger alerts:** Every 10 seconds, a method
    annotated with `@Scheduled` aggregates each device's energy
    consumption over the previous hour. It asks the Device Service which
    user owns each device, aggregates the results per user, and
    publishes a message to `energy-alerts` when a user's threshold is
    exceeded.

3.  **Expose usage data:** It provides an API to retrieve a user's
    device consumption over a specified number of days:

    ``` http
    GET /api/v1/usage/{userId}?days=3
    ```

#### Why InfluxDB instead of MySQL?

Energy readings are high-volume data points associated with timestamps.
Typical queries focus on time ranges, such as a device's consumption
during the last hour.

A time-series database is designed for this type of workload. InfluxDB
also supports data-retention policies; this project uses a one-week
retention period. Its query language is **Flux**.

### 5.5 Alert Service

The Alert Service consumes messages from the `energy-alerts` Kafka topic
and sends email notifications using `JavaMailSender`.

It also stores each alert attempt in the `alert` table, including
whether the email was sent successfully or failed.

During local development, emails are captured by Mailpit rather than
sent to real recipients.

### 5.6 Insight Service

The Insight Service retrieves a user's energy consumption for the
previous three days from the Usage Service. It places this information
in a prompt and sends it to a locally running AI model through
**Ollama**, using **Spring AI**.

Available endpoints:

``` http
GET /api/v1/insight/saving-tips/{userId}
GET /api/v1/insight/overview/{userId}
```

-   `saving-tips`: generates recommendations for reducing energy
    consumption.
-   `overview`: generates a summary of the user's energy usage.

The system prompt is defined in `OllamaConfig` and instructs the model
to act as an energy-saving expert.

The configured model is `deepseek-coder`, which is primarily designed
for coding tasks. A general-purpose model may produce more suitable
energy-saving recommendations.

## 6. End-to-End Data Flow

Here is what happens when a device sends a new energy reading:

1.  The device, or the local simulator, sends the reading to the
    Ingestion Service.
2.  The Ingestion Service publishes the reading to the `energy-usage`
    Kafka topic.
3.  The Usage Service consumes the message and stores the reading in
    InfluxDB.
4.  Every 10 seconds, the scheduled task aggregates the previous hour's
    usage and compares it with each user's configured threshold.
5.  If a threshold is exceeded, the Usage Service publishes an alert
    message to the `energy-alerts` topic.
6.  The Alert Service consumes the message, sends an email, and records
    the result in MySQL.

You can follow this workflow yourself using Kafka UI and Mailpit.
Watching messages move through Kafka and then checking the captured
email is one of the quickest ways to understand how the services
communicate.

## 7. Security and Resilience

### 7.1 API Gateway

The API Gateway is the system's single external entry point, running on
port `9000`. It uses Spring Cloud Gateway to route incoming requests to
the appropriate service.

This means clients do not need to know the internal service addresses,
and cross-cutting concerns such as authentication can be handled at the
gateway.

The Usage Service does not have a route configured in the Gateway; it is
called internally by other services.

### 7.2 Circuit Breaker

A Circuit Breaker prevents an application from repeatedly calling a
service that is failing. It works like an electrical circuit breaker and
has three states:

-   **Closed:** Requests are allowed through, and failures are
    monitored.
-   **Open:** Once the failure threshold is reached, calls are rejected
    immediately and a fallback response is returned (`503`).
-   **Half-open:** After a configured delay, a limited number of test
    requests are allowed. If they succeed, the circuit closes; if they
    fail, it opens again.

The current Resilience4j configuration:

-   Monitors the last 8 calls.
-   Requires at least 4 calls before evaluating the failure rate.
-   Opens the circuit if the failure rate reaches 20%.
-   Keeps the circuit open for 5 seconds.
-   Allows 2 test calls in the half-open state.

### 7.3 Security: Keycloak and JWT

-   **Keycloak:** An identity and access management server that handles
    users and token issuing, rather than requiring the application to
    implement all of that functionality itself.
-   **JWT:** A signed token sent with requests using the
    `Authorization: Bearer <token>` header.
-   **Resource Server:** The Gateway validates the token's signature
    using the public key obtained from Keycloak through its JWKS
    endpoint. Requests without a valid token receive `401 Unauthorized`.
-   **Client Credentials Flow:** The flow used in this project. An
    application, rather than a human user, requests an access token
    using its client ID and client secret.

#### Initial Keycloak configuration

The Keycloak realm configuration file is not included in the repository,
so the realm and client need to be created manually.

1.  Open `http://localhost:8091` and sign in using the local development
    credentials `admin / admin`.
2.  Create a realm named `het-security-realm`. It must match the realm
    name configured in `application.properties`.
3.  Create a client and enable **Client authentication** and **Service
    accounts roles**.
4.  Open the Credentials tab and copy the client secret.
5.  In Postman, select OAuth 2.0, choose the Client Credentials grant
    type, and request a token.

> **Important:** Authentication is configured at the API Gateway only.
> If a service is accessed directly through its own port, it currently
> responds without requiring a token. This is a security limitation that
> should be addressed before treating the setup as production-ready.

## 8. Monitoring and Observability

The project uses the following tools to monitor application health and
performance:

-   **Spring Boot Actuator:** Exposes operational endpoints such as
    `/actuator/health`.
-   **Micrometer:** Collects application metrics such as request counts,
    errors, and memory usage, and exposes them through
    `/actuator/prometheus`.
-   **Prometheus:** Scrapes metrics from each service every 15 seconds
    and stores them.
-   **Grafana:** Visualizes the collected metrics. The provided
    dashboard includes request rate, 4xx and 5xx errors, JVM memory
    usage, and service availability.

A useful experiment is to stop one of the services and observe what
happens in the Grafana dashboard and the Circuit Breaker.

## 9. Testing

An integration test verifies application behavior while interacting with
real infrastructure components.

**Testcontainers** starts a MySQL container during the test and removes
it afterward. This makes the test independent of a manually installed
local MySQL instance.

Important annotations used in the tests:

-   `@Container`: Declares the container used by the test.
-   `@ServiceConnection`: Connects Spring Boot to the container without
    requiring a manually configured database URL.
-   `@SpringBootTest(RANDOM_PORT)`: Starts the application on a random
    port so the test can send real HTTP requests to it.

Currently, integration tests are available in the User Service only.
They cover creating, updating, and deleting users, as well as saving
data through the repository.

Run the tests with:

``` bash
cd user-service
./mvnw test
```

## 10. API Documentation and AGENTS.md

### OpenAPI / Swagger

OpenAPI and Swagger provide an interactive page that documents available
endpoints and allows you to try them.

Swagger is available for the User and Device services and is aggregated
through the Gateway at:

``` text
http://localhost:9000/swagger-ui.html
```

### AGENTS.md

`AGENTS.md` provides project structure and setup instructions for AI
coding tools such as GitHub Copilot.

It is a documentation file, not an application feature and not an
implementation of AI agents.

Always verify its instructions against the actual code. For example, the
current `curl` example in the file uses `watts` and a string value such
as `"dev-1"`, while the ingestion API expects `energyConsumed` and a
numeric `deviceId`.

## 11. Known Limitations and Potential Improvements

This is an educational project, and the following are some of the main
limitations identified in the current implementation:

  -----------------------------------------------------------------------
Limitation                          Potential improvement
  ----------------------------------- -----------------------------------
The same alert can be sent every 10 Add a cooldown period or store the
seconds while a user remains above  last alert timestamp to prevent
the threshold.                      repeated notifications within a
configured period.

The Usage Service calls the Device  Introduce batch endpoints or use a
and User services individually,     Redis cache.
which can lead to an N+1 request    
problem.

Kafka consumers do not currently    Configure a Spring Kafka error
have retry handling or a Dead       handler and a suitable dead-letter
Letter Topic.                       strategy.

The Kafka topic has only one        Increase the number of partitions
partition.                          and use `deviceId` as the message
key.

Fallback routes use the same path,  Give each service a distinct
which may cause a fallback to       fallback path.
return a response intended for      
another service.

The `issuer-uri` property contains  Correct the property name.
a comma instead of a dot            
(`jwt,issuer-uri`).

All services use the same database. Consider giving each service
ownership of its own database.

Passwords are stored directly in    Move credentials to environment
configuration files.                variables or a proper
secrets-management solution.

Both simulator implementations use  Keep only the intended simulator
`@Scheduled`, so both may run at    active.
the same time.

The InfluxDB token is stored in a   Move it to an environment variable
file committed to GitHub.           and rotate the exposed token.

Request input validation is         Add validation using `@Valid` and
missing.                            appropriate constraints.

The Insight Service may fail when a Handle cases where
user has no devices.                `devices == null` or no devices are
available.
  -----------------------------------------------------------------------

Working on the first two or three improvements is a good way to deepen
your understanding of the codebase and make the project more your own.

## 12. Interview Questions

### Why use Kafka between the Ingestion and Usage Services?

The Ingestion Service can accept readings without waiting for the Usage
Service to process them. If processing becomes slow or the consumer is
temporarily unavailable, messages can remain in Kafka until they are
consumed.

### What is a Kafka consumer group?

A consumer group is a set of consumers that share the work of reading a
topic's partitions. Each partition is assigned to one consumer in the
group at a time. With only one partition, only one consumer in that
group can actively process that partition.

### What happens if a consumer processes the same message more than once?

For the current InfluxDB write pattern, writing the same measurement
with the same tags and timestamp can overwrite the existing point rather
than create a separate one. However, the email notification may still be
sent more than once. This is why idempotent processing is important.

### Why use InfluxDB?

The application stores a large volume of timestamped readings and
frequently queries data over time ranges. InfluxDB is designed for
time-series workloads and supports data-retention policies.

### What is the difference between a Circuit Breaker and Retry?

-   **Retry** attempts an operation again after a failure.
-   **Circuit Breaker** stops sending requests to a failing dependency
    once a configured failure threshold is reached.

They solve different problems and can be used together when configured
carefully.

### How can the Gateway validate JWTs without contacting Keycloak for every request?

The Gateway obtains Keycloak's public signing key and can cache it. It
then validates token signatures locally instead of asking Keycloak to
validate every incoming request.

### Why use Flyway instead of `ddl-auto=update`?

Flyway provides explicit, versioned database migrations that can be
reviewed and tracked in Git. This makes schema changes more predictable
across environments.

### Can the current system handle 41,000 readings per second?

That is a design target based on assumptions, not a verified capacity
result. No load test has been performed to prove that the current
implementation can handle this rate. Reaching that scale would likely
require more Kafka partitions, multiple service instances, and optimized
or batched database writes.

------------------------------------------------------------------------

## Notes

This README documents the current implementation and the limitations
identified during review. The scale figures are design assumptions, not
benchmark results. Configuration details may need to be adjusted as the
project evolves.
