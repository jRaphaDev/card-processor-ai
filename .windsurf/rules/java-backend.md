# Java Backend Rules

## Stack

- Java 21+
- Quarkus 3.x
- Maven
- PostgreSQL
- Kafka or Redpanda
- Redis when needed
- OpenTelemetry
- Testcontainers
- JUnit 5
- AssertJ
- WireMock
- ArchUnit

## Architecture

Use hexagonal architecture:

- domain
- application
- ports/in
- ports/out
- adapters/in/rest
- adapters/out/persistence
- adapters/out/messaging
- adapters/out/external
- config

## Domain rules

- Aggregates must protect invariants.
- Value Objects must validate themselves.
- Commands must be explicit.
- Domain Events must be immutable.
- Use BigDecimal for money.
- Use CurrencyUnit or explicit currency fields.
- Use UUID/ULID for IDs.

## Forbidden

- No business logic in controllers.
- No business logic in repositories.
- No direct entity exposure.
- No floating point for money.
- No raw card data in logs.
