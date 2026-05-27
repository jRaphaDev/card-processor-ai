package com.cardprocessor.authorization.domain.model;

import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.event.AuthorizationApproved;
import com.cardprocessor.authorization.domain.event.AuthorizationDeclined;
import com.cardprocessor.authorization.domain.event.AuthorizationRequested;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import com.cardprocessor.shared.event.BaseEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthorizationTest {

    private AuthorizeTransactionCommand validCommand;

    @BeforeEach
    void setUp() {
        validCommand = new AuthorizeTransactionCommand(
                CardId.of(UUID.randomUUID()),
                AccountId.of(UUID.randomUUID()),
                MerchantId.of("MERCHANT-001"),
                Money.of("250.00", "BRL"),
                MCC.of("5411"),
                Instant.now(),
                IdempotencyKey.generate()
        );
    }

    @Nested
    class Creation {

        @Test
        void shouldCreateAuthorizationInPendingStatus() {
            Authorization auth = Authorization.create(validCommand);

            assertThat(auth.getId()).isNotNull();
            assertThat(auth.getStatus()).isEqualTo(AuthorizationStatus.PENDING);
            assertThat(auth.isPending()).isTrue();
            assertThat(auth.getCardId()).isEqualTo(validCommand.cardId());
            assertThat(auth.getAccountId()).isEqualTo(validCommand.accountId());
            assertThat(auth.getMerchantId()).isEqualTo(validCommand.merchantId());
            assertThat(auth.getAmount()).isEqualTo(validCommand.amount());
            assertThat(auth.getMcc()).isEqualTo(validCommand.mcc());
            assertThat(auth.getIdempotencyKey()).isEqualTo(validCommand.idempotencyKey());
            assertThat(auth.getCreatedAt()).isNotNull();
        }

        @Test
        void shouldRaiseAuthorizationRequestedEvent() {
            Authorization auth = Authorization.create(validCommand);

            List<BaseEvent> events = auth.pullDomainEvents();
            assertThat(events).hasSize(1);
            assertThat(events.get(0)).isInstanceOf(AuthorizationRequested.class);

            AuthorizationRequested event = (AuthorizationRequested) events.get(0);
            assertThat(event.getAuthorizationId()).isEqualTo(auth.getId());
            assertThat(event.getCardId()).isEqualTo(validCommand.cardId());
            assertThat(event.getAccountId()).isEqualTo(validCommand.accountId());
            assertThat(event.getMerchantId()).isEqualTo(validCommand.merchantId());
            assertThat(event.getAmount()).isEqualTo(validCommand.amount());
            assertThat(event.getMcc()).isEqualTo(validCommand.mcc());
            assertThat(event.getEventType()).isEqualTo("AuthorizationRequested");
            assertThat(event.getVersion()).isEqualTo(1);
        }

        @Test
        void shouldRejectNullCommand() {
            assertThatThrownBy(() -> Authorization.create(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    class Approval {

        @Test
        void shouldApproveWhenPending() {
            Authorization auth = Authorization.create(validCommand);
            auth.pullDomainEvents(); // clear creation events

            auth.approve();

            assertThat(auth.getStatus()).isEqualTo(AuthorizationStatus.APPROVED);
            assertThat(auth.isApproved()).isTrue();
        }

        @Test
        void shouldRaiseAuthorizationApprovedEvent() {
            Authorization auth = Authorization.create(validCommand);
            auth.pullDomainEvents();

            auth.approve();

            List<BaseEvent> events = auth.pullDomainEvents();
            assertThat(events).hasSize(1);
            assertThat(events.get(0)).isInstanceOf(AuthorizationApproved.class);

            AuthorizationApproved event = (AuthorizationApproved) events.get(0);
            assertThat(event.getAuthorizationId()).isEqualTo(auth.getId());
            assertThat(event.getReservedAmount()).isEqualTo(validCommand.amount());
        }

        @Test
        void shouldNotApproveWhenAlreadyApproved() {
            Authorization auth = Authorization.create(validCommand);
            auth.approve();

            assertThatThrownBy(auth::approve)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("not pending");
        }

        @Test
        void shouldNotApproveWhenDeclined() {
            Authorization auth = Authorization.create(validCommand);
            auth.decline(DeclineReason.INSUFFICIENT_LIMIT);

            assertThatThrownBy(auth::approve)
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    class Decline {

        @Test
        void shouldDeclineWhenPending() {
            Authorization auth = Authorization.create(validCommand);
            auth.pullDomainEvents();

            auth.decline(DeclineReason.INSUFFICIENT_LIMIT);

            assertThat(auth.getStatus()).isEqualTo(AuthorizationStatus.DECLINED);
            assertThat(auth.isDeclined()).isTrue();
            assertThat(auth.getDeclineReason()).isEqualTo(DeclineReason.INSUFFICIENT_LIMIT);
        }

        @Test
        void shouldRaiseAuthorizationDeclinedEvent() {
            Authorization auth = Authorization.create(validCommand);
            auth.pullDomainEvents();

            auth.decline(DeclineReason.CARD_INACTIVE);

            List<BaseEvent> events = auth.pullDomainEvents();
            assertThat(events).hasSize(1);
            assertThat(events.get(0)).isInstanceOf(AuthorizationDeclined.class);

            AuthorizationDeclined event = (AuthorizationDeclined) events.get(0);
            assertThat(event.getAuthorizationId()).isEqualTo(auth.getId());
            assertThat(event.getReason()).isEqualTo(DeclineReason.CARD_INACTIVE);
        }

        @Test
        void shouldNotDeclineWhenAlreadyDeclined() {
            Authorization auth = Authorization.create(validCommand);
            auth.decline(DeclineReason.FRAUD_SUSPECTED);

            assertThatThrownBy(() -> auth.decline(DeclineReason.INSUFFICIENT_LIMIT))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        void shouldRejectNullDeclineReason() {
            Authorization auth = Authorization.create(validCommand);

            assertThatThrownBy(() -> auth.decline(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    class Reversal {

        @Test
        void shouldReverseApprovedAuthorization() {
            Authorization auth = Authorization.create(validCommand);
            auth.approve();

            auth.reverse();

            assertThat(auth.getStatus()).isEqualTo(AuthorizationStatus.REVERSED);
        }

        @Test
        void shouldNotReversePendingAuthorization() {
            Authorization auth = Authorization.create(validCommand);

            assertThatThrownBy(auth::reverse)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Cannot reverse");
        }

        @Test
        void shouldNotReverseDeclinedAuthorization() {
            Authorization auth = Authorization.create(validCommand);
            auth.decline(DeclineReason.INSUFFICIENT_LIMIT);

            assertThatThrownBy(auth::reverse)
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    class DomainEvents {

        @Test
        void pullDomainEventsShouldClearEvents() {
            Authorization auth = Authorization.create(validCommand);

            List<BaseEvent> firstPull = auth.pullDomainEvents();
            assertThat(firstPull).hasSize(1);

            List<BaseEvent> secondPull = auth.pullDomainEvents();
            assertThat(secondPull).isEmpty();
        }

        @Test
        void shouldAccumulateMultipleEvents() {
            Authorization auth = Authorization.create(validCommand);
            // AuthorizationRequested is already raised
            auth.approve();
            // AuthorizationApproved is now raised

            List<BaseEvent> events = auth.pullDomainEvents();
            assertThat(events).hasSize(2);
            assertThat(events.get(0)).isInstanceOf(AuthorizationRequested.class);
            assertThat(events.get(1)).isInstanceOf(AuthorizationApproved.class);
        }
    }
}
