# Domain Map

## Bounded Contexts

1. Customer Account
2. Card Management
3. Credit Limit
4. Authorization
5. Transaction Lifecycle
6. Installments
7. Billing
8. Payment
9. Ledger
10. Fraud
11. Dispute/Chargeback
12. Reconciliation
13. Operations Backoffice
14. Notification

## Critical Aggregates

- Account
- Card
- CreditLimit
- Authorization
- Transaction
- Invoice
- LedgerEntry
- DisputeCase
- ReconciliationBatch

## Ubiquitous Language

- PAN: Primary Account Number
- Available Limit: limite disponível
- Reserved Limit: limite reservado por autorização
- Capture: confirmação financeira da compra
- Reversal: desfazimento de autorização
- Chargeback: contestação
- Ledger: livro contábil imutável
