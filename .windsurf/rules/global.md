# Global Engineering Rules

- Use SDD as source of truth.
- Do not generate production code without matching spec.
- Prefer small, reviewable changes.
- Always create tests before or together with implementation.
- All financial commands must be idempotent.
- Use explicit domain language.
- Do not leak infrastructure concerns into domain model.
- Do not expose entities directly in APIs.
- Do not log sensitive cardholder data.
- Every decision must consider security, auditability, latency, consistency and operability.
