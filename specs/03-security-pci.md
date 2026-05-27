# Security and PCI Specification

## Data classification

- PAN: highly sensitive
- CVV: never store
- Card token: sensitive
- Customer PII: sensitive
- Transaction data: confidential
- Ledger data: confidential and immutable

## Controls

- Tokenization for PAN.
- Encryption at rest and in transit.
- Masking in UI/logs/traces.
- RBAC and MFA for backoffice.
- Immutable audit logs.
- Secret rotation.
- Security scans in pipeline.
- Segmented environments.
