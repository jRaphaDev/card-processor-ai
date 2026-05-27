-- V2: Authorization bounded context tables

CREATE TABLE cardprocessor.authorizations (
    id              UUID            PRIMARY KEY,
    card_id         UUID            NOT NULL,
    account_id      UUID            NOT NULL,
    merchant_id     VARCHAR(64)     NOT NULL,
    amount          NUMERIC(19,2)   NOT NULL,
    currency        CHAR(3)         NOT NULL,
    mcc             CHAR(4)         NOT NULL,
    transaction_dt  TIMESTAMPTZ     NOT NULL,
    idempotency_key VARCHAR(255)    NOT NULL,
    status          VARCHAR(20)     NOT NULL,
    decline_reason  VARCHAR(40),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    version         BIGINT          NOT NULL DEFAULT 0,

    CONSTRAINT uq_authorizations_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT chk_authorizations_status CHECK (status IN ('PENDING','APPROVED','DECLINED','REVERSED'))
);

CREATE INDEX idx_authorizations_card_id ON cardprocessor.authorizations (card_id);
CREATE INDEX idx_authorizations_account_id ON cardprocessor.authorizations (account_id);
CREATE INDEX idx_authorizations_created_at ON cardprocessor.authorizations (created_at);

-- Transactional Outbox table for domain events
CREATE TABLE cardprocessor.outbox_events (
    id              UUID            PRIMARY KEY,
    aggregate_type  VARCHAR(100)    NOT NULL,
    aggregate_id    UUID            NOT NULL,
    event_type      VARCHAR(100)    NOT NULL,
    payload         JSONB           NOT NULL,
    occurred_at     TIMESTAMPTZ     NOT NULL,
    published       BOOLEAN         NOT NULL DEFAULT FALSE,
    published_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX idx_outbox_events_unpublished ON cardprocessor.outbox_events (published, created_at)
    WHERE published = FALSE;
