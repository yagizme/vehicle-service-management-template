# Vehicle Service Management – student starter

Compilable starter template for COMP 301 Assignment 1. Java 21, Spring Boot 4.2.0, Maven, Spring Web, Spring Data JPA, H2 and Spring `RestClient`. This is not a completed solution: implement all `TODO` items and complete the assignment rubric.
muhammed yagiz 20212905014
## Run locally (no Docker)
1. Start instructor `parts-inventory-service` at port 8081.
2. Run `mvn spring-boot:run` here. Vehicle service listens on port 8080.
3. Health check: `GET http://localhost:8080/api/health`.
4. H2 console: `http://localhost:8080/h2-console`; JDBC URL `jdbc:h2:mem:vehiclesdb`, user `sa`, blank password.

## Included
- Customer, Vehicle, ServiceAppointment and AppointmentItem entity skeletons with relationships
- JPQL and Named Query repository declarations
- Customer and vehicle registration/list endpoints
- `RestClient` wrapper skeleton and appointment service/controller TODOs

## Your implementation
Complete appointment creation and retrieval; remote part lookup and availability checks; error mapping (404, 409, 503, 400); server-side prices/totals; all required endpoints; `@RestControllerAdvice`; tests; and JSON-safe DTO responses (avoid bidirectional entity serialization recursion). Refer to the lab handout for full requirements.
