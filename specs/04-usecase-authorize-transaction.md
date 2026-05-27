# Use Case: Authorize Transaction

## Goal

Authorize or decline a credit card transaction in real time.

## Input

- cardId
- accountId
- merchantId
- amount
- currency
- mcc
- transactionDateTime
- idempotencyKey

## Rules

- Card must be active.
- Account must be active.
- Available limit must be sufficient.
- Fraud rules must approve or not block.
- Duplicate idempotency key must return same result.
- Every decision must create an audit trail.
- No sensitive data in logs.

## Events

- AuthorizationRequested.v1
- AuthorizationApproved.v1
- AuthorizationDeclined.v1
- CreditLimitReserved.v1

## Acceptance Criteria

- P95 latency below 300ms in normal conditions.
- Idempotency verified by tests.
- Contract tests for API.
- Unit tests for domain rules.
- Integration tests with database and Kafka.
