# Fluxo: Criar Conta → Autorizar Transação

## Diagrama de Sequência (End-to-End)

```mermaid
sequenceDiagram
    participant Client as Cliente/Backoffice
    participant ACC as Account Service
    participant CARD as Card Service
    participant LIMIT as Credit Limit Service
    participant AUTH as Authorization Service
    participant FRAUD as Fraud Service
    participant LEDGER as Ledger Service
    participant KAFKA as Kafka (Events)

    %% === FASE 1: Onboarding ===
    rect rgb(230, 245, 230)
    Note over Client,KAFKA: FASE 1 — Onboarding
    Client->>ACC: POST /v1/accounts
    ACC->>ACC: Validar documento (CPF/CNPJ)
    ACC-->>Client: 201 Created (accountId)
    ACC->>KAFKA: AccountCreated event
    end

    %% === FASE 2: Emissão do Cartão ===
    rect rgb(230, 240, 255)
    Note over Client,KAFKA: FASE 2 — Emissão do Cartão
    Client->>CARD: POST /v1/cards {accountId}
    CARD->>CARD: Gerar PAN tokenizado
    CARD-->>Client: 201 Created (cardId, lastFour)
    CARD->>KAFKA: CardIssued event
    end

    %% === FASE 3: Ativação do Cartão ===
    rect rgb(255, 245, 230)
    Note over Client,KAFKA: FASE 3 — Ativação
    Client->>CARD: POST /v1/cards/{cardId}/activate
    CARD->>CARD: Validar CVV + últimos 4 dígitos
    CARD-->>Client: 200 OK (status=ACTIVE)
    CARD->>KAFKA: CardActivated event
    end

    %% === FASE 4: Atribuição de Limite ===
    rect rgb(245, 230, 255)
    Note over Client,KAFKA: FASE 4 — Limite de Crédito
    Client->>LIMIT: PUT /v1/accounts/{accountId}/credit-limit
    LIMIT->>LIMIT: Registrar limite total
    LIMIT-->>Client: 200 OK (totalLimit, availableLimit)
    LIMIT->>KAFKA: CreditLimitAssigned event
    end

    %% === FASE 5: Autorização ===
    rect rgb(255, 230, 230)
    Note over Client,KAFKA: FASE 5 — Autorização de Transação
    Client->>AUTH: POST /v1/authorizations {cardId, amount, mcc}
    AUTH->>CARD: Verificar status do cartão
    CARD-->>AUTH: ACTIVE ✓
    AUTH->>FRAUD: POST /v1/fraud/evaluate
    FRAUD->>FRAUD: Avaliar risco (regras + score)
    FRAUD-->>AUTH: riskLevel=LOW ✓
    AUTH->>LIMIT: POST /credit-limit/reserve {amount}
    LIMIT->>LIMIT: availableLimit -= amount
    LIMIT-->>AUTH: Reserva OK ✓
    AUTH->>AUTH: Decisão = APPROVED
    AUTH-->>Client: 200 OK {authorizationId, decision=APPROVED}
    AUTH->>KAFKA: AuthorizationApproved event
    KAFKA->>LEDGER: Registrar lançamento contábil
    end
```

## Diagrama de Estados (Lifecycle do Cartão)

```mermaid
stateDiagram-v2
    [*] --> ISSUED: POST /v1/cards
    ISSUED --> ACTIVE: POST /activate
    ACTIVE --> BLOCKED: POST /block
    BLOCKED --> ACTIVE: POST /unblock
    ACTIVE --> CANCELLED: POST /cancel
    BLOCKED --> CANCELLED: POST /cancel
    CANCELLED --> [*]
```

## Diagrama de Estados (Authorization)

```mermaid
stateDiagram-v2
    [*] --> PENDING: Recebida
    PENDING --> APPROVED: Limite OK + Fraud OK + Card ACTIVE
    PENDING --> DECLINED: Limite insuficiente / Fraud HIGH / Card BLOCKED
    APPROVED --> CAPTURED: POST /capture
    APPROVED --> REVERSED: POST /reversal
    CAPTURED --> REFUNDED: POST /refund (parcial ou total)
    DECLINED --> [*]
    REVERSED --> [*]
    CAPTURED --> [*]
    REFUNDED --> [*]
```

## Fluxo Simplificado (Passo a Passo)

```
┌─────────────────────────────────────────────────────────────────────┐
│                        JORNADA COMPLETA                              │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  1. CRIAR CONTA                                                     │
│     POST /v1/accounts                                               │
│     → Valida CPF/CNPJ → Persiste → Emite AccountCreated            │
│                          │                                          │
│                          ▼                                          │
│  2. EMITIR CARTÃO                                                   │
│     POST /v1/cards                                                  │
│     → Gera PAN tokenizado → status=ISSUED → Emite CardIssued       │
│                          │                                          │
│                          ▼                                          │
│  3. ATIVAR CARTÃO                                                   │
│     POST /v1/cards/{id}/activate                                    │
│     → Valida CVV + last4 → status=ACTIVE → Emite CardActivated     │
│                          │                                          │
│                          ▼                                          │
│  4. DEFINIR LIMITE                                                  │
│     PUT /v1/accounts/{id}/credit-limit                              │
│     → totalLimit=5000 BRL → availableLimit=5000 BRL                 │
│                          │                                          │
│                          ▼                                          │
│  5. AUTORIZAR TRANSAÇÃO                                             │
│     POST /v1/authorizations                                         │
│     → Verifica cartão ACTIVE                                        │
│     → Avalia fraude (riskLevel)                                     │
│     → Reserva limite (availableLimit -= amount)                     │
│     → Decisão: APPROVED / DECLINED                                  │
│     → Emite AuthorizationApproved / AuthorizationDeclined           │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

## Motivos de Recusa (DECLINED)

| Código | Motivo |
|--------|--------|
| `INSUFFICIENT_LIMIT` | Limite disponível < valor da compra |
| `CARD_BLOCKED` | Cartão bloqueado |
| `CARD_NOT_ACTIVE` | Cartão não ativado |
| `FRAUD_HIGH_RISK` | Score de fraude acima do threshold |
| `ACCOUNT_BLOCKED` | Conta bloqueada |
| `INVALID_MCC` | MCC restrito para este cartão |
