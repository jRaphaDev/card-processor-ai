package com.cardprocessor.authorization.application.usecase;

import com.cardprocessor.authorization.application.port.in.AuthorizationResult;
import com.cardprocessor.authorization.application.port.out.AccountStatusPort;
import com.cardprocessor.authorization.application.port.out.CardStatusPort;
import com.cardprocessor.authorization.application.port.out.CreditLimitPort;
import com.cardprocessor.authorization.application.port.out.FindAuthorizationByIdempotencyKeyPort;
import com.cardprocessor.authorization.application.port.out.PublishAuthorizationEventPort;
import com.cardprocessor.authorization.application.port.out.SaveAuthorizationPort;
import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.Authorization;
import com.cardprocessor.authorization.domain.model.AuthorizationStatus;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthorizeTransactionUseCaseTest {

    private FindAuthorizationByIdempotencyKeyPort findByIdempotencyKey;
    private CardStatusPort cardStatus;
    private AccountStatusPort accountStatus;
    private CreditLimitPort creditLimit;
    private SaveAuthorizationPort saveAuthorization;
    private PublishAuthorizationEventPort publishEvents;

    private AuthorizeTransactionUseCase useCase;
    private AuthorizeTransactionCommand validCommand;

    @BeforeEach
    void setUp() {
        findByIdempotencyKey = mock(FindAuthorizationByIdempotencyKeyPort.class);
        cardStatus = mock(CardStatusPort.class);
        accountStatus = mock(AccountStatusPort.class);
        creditLimit = mock(CreditLimitPort.class);
        saveAuthorization = mock(SaveAuthorizationPort.class);
        publishEvents = mock(PublishAuthorizationEventPort.class);

        useCase = new AuthorizeTransactionUseCase(
                findByIdempotencyKey, cardStatus, accountStatus,
                creditLimit, saveAuthorization, publishEvents
        );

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
    class HappyPath {

        @BeforeEach
        void allChecksPass() {
            when(findByIdempotencyKey.findByIdempotencyKey(any())).thenReturn(Optional.empty());
            when(cardStatus.isCardActive(any())).thenReturn(true);
            when(accountStatus.isAccountActive(any())).thenReturn(true);
            when(creditLimit.hasAvailableLimit(any(), any())).thenReturn(true);
        }

        @Test
        void shouldApproveWhenAllChecksPass() {
            AuthorizationResult result = useCase.execute(validCommand);

            assertThat(result.isApproved()).isTrue();
            assertThat(result.status()).isEqualTo(AuthorizationStatus.APPROVED);
            assertThat(result.authorizationId()).isNotNull();
        }

        @Test
        void shouldPersistAuthorization() {
            useCase.execute(validCommand);

            ArgumentCaptor<Authorization> captor = ArgumentCaptor.forClass(Authorization.class);
            verify(saveAuthorization).save(captor.capture());

            Authorization saved = captor.getValue();
            assertThat(saved.isApproved()).isTrue();
            assertThat(saved.getCardId()).isEqualTo(validCommand.cardId());
        }

        @Test
        void shouldReserveCreditLimit() {
            useCase.execute(validCommand);

            verify(creditLimit).reserveLimit(validCommand.accountId(), validCommand.amount());
        }

        @Test
        void shouldPublishEvents() {
            useCase.execute(validCommand);

            verify(publishEvents).publishAll(any());
        }
    }

    @Nested
    class Idempotency {

        @Test
        void shouldReturnExistingResultForDuplicateIdempotencyKey() {
            Authorization existing = Authorization.create(validCommand);
            existing.approve();
            existing.pullDomainEvents(); // clear events

            when(findByIdempotencyKey.findByIdempotencyKey(validCommand.idempotencyKey()))
                    .thenReturn(Optional.of(existing));

            AuthorizationResult result = useCase.execute(validCommand);

            assertThat(result.isApproved()).isTrue();
            assertThat(result.authorizationId()).isEqualTo(existing.getId());
        }

        @Test
        void shouldNotSaveOrPublishOnDuplicateKey() {
            Authorization existing = Authorization.create(validCommand);
            existing.approve();
            existing.pullDomainEvents();

            when(findByIdempotencyKey.findByIdempotencyKey(validCommand.idempotencyKey()))
                    .thenReturn(Optional.of(existing));

            useCase.execute(validCommand);

            verify(saveAuthorization, never()).save(any());
            verify(publishEvents, never()).publishAll(any());
            verify(cardStatus, never()).isCardActive(any());
        }
    }

    @Nested
    class CardInactive {

        @BeforeEach
        void cardIsInactive() {
            when(findByIdempotencyKey.findByIdempotencyKey(any())).thenReturn(Optional.empty());
            when(cardStatus.isCardActive(any())).thenReturn(false);
        }

        @Test
        void shouldDeclineWithCardInactive() {
            AuthorizationResult result = useCase.execute(validCommand);

            assertThat(result.isApproved()).isFalse();
            assertThat(result.status()).isEqualTo(AuthorizationStatus.DECLINED);
            assertThat(result.declineReason()).isEqualTo(DeclineReason.CARD_INACTIVE);
        }

        @Test
        void shouldNotCheckLimitOrReserve() {
            useCase.execute(validCommand);

            verify(creditLimit, never()).hasAvailableLimit(any(), any());
            verify(creditLimit, never()).reserveLimit(any(), any());
        }
    }

    @Nested
    class AccountInactive {

        @BeforeEach
        void accountIsInactive() {
            when(findByIdempotencyKey.findByIdempotencyKey(any())).thenReturn(Optional.empty());
            when(cardStatus.isCardActive(any())).thenReturn(true);
            when(accountStatus.isAccountActive(any())).thenReturn(false);
        }

        @Test
        void shouldDeclineWithAccountInactive() {
            AuthorizationResult result = useCase.execute(validCommand);

            assertThat(result.isApproved()).isFalse();
            assertThat(result.declineReason()).isEqualTo(DeclineReason.ACCOUNT_INACTIVE);
        }

        @Test
        void shouldNotCheckLimitOrReserve() {
            useCase.execute(validCommand);

            verify(creditLimit, never()).hasAvailableLimit(any(), any());
            verify(creditLimit, never()).reserveLimit(any(), any());
        }
    }

    @Nested
    class InsufficientLimit {

        @BeforeEach
        void limitInsufficient() {
            when(findByIdempotencyKey.findByIdempotencyKey(any())).thenReturn(Optional.empty());
            when(cardStatus.isCardActive(any())).thenReturn(true);
            when(accountStatus.isAccountActive(any())).thenReturn(true);
            when(creditLimit.hasAvailableLimit(any(), any())).thenReturn(false);
        }

        @Test
        void shouldDeclineWithInsufficientLimit() {
            AuthorizationResult result = useCase.execute(validCommand);

            assertThat(result.isApproved()).isFalse();
            assertThat(result.declineReason()).isEqualTo(DeclineReason.INSUFFICIENT_LIMIT);
        }

        @Test
        void shouldNotReserveLimit() {
            useCase.execute(validCommand);

            verify(creditLimit, never()).reserveLimit(any(), any());
        }

        @Test
        void shouldStillPersistDeclinedAuthorization() {
            useCase.execute(validCommand);

            ArgumentCaptor<Authorization> captor = ArgumentCaptor.forClass(Authorization.class);
            verify(saveAuthorization).save(captor.capture());
            assertThat(captor.getValue().isDeclined()).isTrue();
        }
    }

    @Nested
    class InputValidation {

        @Test
        void shouldRejectNullCommand() {
            assertThatThrownBy(() -> useCase.execute(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }
}
