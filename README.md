# Spring Boot 4 with OpenTelemetry Observability

This project demonstrates modern observability for Java microservices using **Spring Boot 4**, **OpenTelemetry**, and the **Grafana LGTM stack** (Loki, Grafana, Tempo, Mimir). It features automatic metrics, traces, and logs export with minimal configuration.

---

## Tech Stack
- **Spring Boot 4.0.1**: Modern Java microservice framework
- **OpenTelemetry**: Unified observability (metrics, traces, logs)
- **Micrometer**: Metrics/tracing bridge
- **Grafana LGTM**: Visualization and storage (Loki for logs, Tempo for traces, Mimir for metrics)
- **H2 Database**: In-memory DB for demo data
- **Spring Data REST**: Auto-exposes JPA repositories as REST endpoints
- **WebClient**: Modern HTTP client
- **Lombok**: Boilerplate reduction
- **Flyway**: DB migrations
- **Docker Compose**: Local orchestration for observability stack

---

## Key Features & Endpoints
- **Automatic OTLP export**: Metrics, traces, and logs sent to Grafana LGTM
- **@Observed**: Custom spans and metrics for REST endpoints
- **Spring Data REST**: `/person` endpoint for CRUD on Person entity
- **Async endpoints**: Demonstrates @Async and context propagation
- **Flyway migration**: DB schema and seed data managed via SQL
- **H2 Console**: Accessible at `/h2-console`

---

## Configuration Highlights

### application.yaml
```yaml
spring:
  application:
    name: spring4-otel
  datasource:
    url: jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true
  flyway:
    enabled: true
    locations: classpath:db/migration

management:
  tracing:
    sampling:
      probability: 1.0
  otlp:
    metrics:
      export:
        url: http://localhost:4318/v1/metrics
  opentelemetry:
    tracing:
      export:
        otlp:
          endpoint: http://localhost:4318/v1/traces
    logging:
      export:
        otlp:
          endpoint: http://localhost:4318/v1/logs
```

### Docker Compose (LGTM Stack)
- Exposes ports 3000 (Grafana), 4318 (OTLP), 3100 (Loki), 3200 (Tempo), 9009 (Mimir)
- Auto-configures endpoints for Spring Boot if using `spring-boot-docker-compose`

---

## Usage
1. **Start Grafana LGTM stack**: `docker compose up -d`
2. **Run the app**: `./mvnw spring-boot:run`
3. **Access endpoints**:
   - REST: `http://localhost:8080/otel/v1/greet`, `/otel/v1/time`, `/otel/v1/async-greet`, `/otel/v1/user/{user}`
   - Data REST: `http://localhost:8080/person`
   - H2 Console: `http://localhost:8080/h2-console`
4. **View in Grafana**: `http://localhost:3000` (default admin/admin)
   - **Tempo**: Traces (search by service name `spring4-otel`)
   - **Mimir/Prometheus**: Metrics (e.g., `http_server_requests_seconds_count`)
   - **Loki**: Logs (search `{service_name="spring4-otel"}`)

---

## Observability Details
- **Metrics**: All HTTP endpoints, JVM, DB, and custom @Observed metrics exported via OTLP
- **Traces**: Distributed tracing for HTTP, DB, and async operations
- **Logs**: Logback logs with trace/span context, exported to Loki
- **@Observed**: Use on controller/service methods for custom spans and metrics
- **Spring Data REST**: Exposes JPA repositories as REST endpoints, observable via HTTP metrics

---

## Extending & Customizing
- Add more entities and repositories for richer data
- Use @Observed and Micrometer for custom metrics/spans
- Customize Flyway migrations for DB changes
- Adjust sampling and retention in application.yaml and LGTM config
- Integrate with other OTLP-compatible backends (Jaeger, New Relic, etc.)

---

## References
- [Spring Boot OpenTelemetry Docs](https://docs.spring.io/spring-boot/reference/actuator/tracing.html)
- [OpenTelemetry](https://opentelemetry.io/)
- [Grafana LGTM Stack](https://grafana.com/solutions/lgtm-stack/)
- [Micrometer](https://micrometer.io/)
- [Spring Data REST](https://docs.spring.io/spring-data/rest/docs/current/reference/html/)
