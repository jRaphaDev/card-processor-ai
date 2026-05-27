# Architecture Specification

## Target Architecture

Start with a modular monorepo. Each bounded context must be isolated enough to become a microservice later.

## Backend pattern

Hexagonal Architecture + DDD.

```txt
api/controller -> application/usecase -> domain -> ports -> adapters
```

## Communication

- REST for external APIs.
- Events for cross-domain state propagation.
- gRPC optional for low-latency internal services.

## Required patterns

- Outbox Pattern
- Idempotency Key
- Saga orchestration/choreography
- Circuit Breaker
- Retry with exponential backoff
- DLQ
- Optimistic locking
- Audit trail
- OpenTelemetry traces
