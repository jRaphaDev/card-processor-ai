# Security and PCI Rules

- Treat PCI DSS as a core architectural constraint.
- Never store CVV.
- Never log PAN.
- PAN must be tokenized or encrypted.
- Display only masked PAN, e.g. **** **** **** 1234.
- Apply least privilege.
- Use mTLS for service-to-service communication in critical paths.
- Use Vault or cloud secret manager.
- Apply SAST, SCA, container scan and IaC scan in CI.
- Threat model every payment flow.
- Audit all administrative actions.
- Protect backoffice with MFA and RBAC.
