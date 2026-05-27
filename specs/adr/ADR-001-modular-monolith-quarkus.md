# ADR-001: Modular Monolith with Quarkus

## Status

Accepted

## Context

We need to choose between:
1. **Spring Boot** vs **Quarkus** as the application framework.
2. **Microservices** vs **Modular Monolith** as the deployment topology.

The project specs (`README.md`, `.windsurf/rules/java-backend.md`) explicitly define Quarkus 3.x as the target stack.

## Decision

### Framework: Quarkus 3.x
- Build-time CDI (Arc) for faster startup and lower memory footprint.
- Native DevServices integration (auto-starts Postgres, Kafka, Redis in dev mode).
- First-class support for OpenTelemetry, SmallRye Reactive Messaging, and Panache.
- Native image readiness for future production optimization.

### Topology: Modular Monolith
- Each bounded context is a separate Maven module with hexagonal architecture.
- A single aggregator module (`platform-app`) produces one deployable.
- Modules communicate via CDI events (intra-process) and Kafka (cross-domain events).
- ArchUnit tests enforce module boundaries.
- Each module can be extracted to an independent service when needed.

## Consequences

- **Positive:** Simpler operations, single deployment pipeline, easier debugging and integration testing.
- **Positive:** Module boundaries enforced by ArchUnit prevent accidental coupling.
- **Negative:** Cannot scale bounded contexts independently (acceptable for initial phase).
- **Mitigation:** Hexagonal architecture + event-driven design makes future extraction mechanical.
