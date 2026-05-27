package com.cardprocessor.authorization.adapter.in.rest;

import com.cardprocessor.authorization.adapter.in.rest.dto.AuthorizationRequestDto;
import com.cardprocessor.authorization.adapter.in.rest.dto.AuthorizationResponseDto;
import com.cardprocessor.authorization.application.port.in.AuthorizationResult;
import com.cardprocessor.authorization.application.port.in.AuthorizeTransactionPort;
import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthorizationResourceTest {

    private AuthorizeTransactionPort authorizeTransaction;
    private AuthorizationResource resource;

    @BeforeEach
    void setUp() {
        authorizeTransaction = mock(AuthorizeTransactionPort.class);
        resource = new AuthorizationResource(authorizeTransaction);
    }

    @Nested
    class HappyPath {

        @Test
        void shouldReturnApprovedResponse() {
            AuthorizationId id = AuthorizationId.generate();
            when(authorizeTransaction.execute(any()))
                    .thenReturn(AuthorizationResult.approved(id));

            AuthorizationRequestDto request = validRequest();
            Response response = resource.authorize("idem-key-123", request);

            assertThat(response.getStatus()).isEqualTo(200);

            AuthorizationResponseDto body = (AuthorizationResponseDto) response.getEntity();
            assertThat(body.authorizationId()).isEqualTo(id.value().toString());
            assertThat(body.decision()).isEqualTo("APPROVED");
            assertThat(body.reasonCode()).isNull();
        }

        @Test
        void shouldReturnDeclinedResponseWithReasonCode() {
            AuthorizationId id = AuthorizationId.generate();
            when(authorizeTransaction.execute(any()))
                    .thenReturn(AuthorizationResult.declined(id, DeclineReason.INSUFFICIENT_LIMIT));

            AuthorizationRequestDto request = validRequest();
            Response response = resource.authorize("idem-key-456", request);

            assertThat(response.getStatus()).isEqualTo(200);

            AuthorizationResponseDto body = (AuthorizationResponseDto) response.getEntity();
            assertThat(body.authorizationId()).isEqualTo(id.value().toString());
            assertThat(body.decision()).isEqualTo("DECLINED");
            assertThat(body.reasonCode()).isEqualTo("INSUFFICIENT_LIMIT");
        }

        @Test
        void shouldPassIdempotencyKeyToCommand() {
            AuthorizationId id = AuthorizationId.generate();
            when(authorizeTransaction.execute(any()))
                    .thenReturn(AuthorizationResult.approved(id));

            resource.authorize("my-unique-key", validRequest());

            ArgumentCaptor<AuthorizeTransactionCommand> captor =
                    ArgumentCaptor.forClass(AuthorizeTransactionCommand.class);
            verify(authorizeTransaction).execute(captor.capture());

            assertThat(captor.getValue().idempotencyKey().value()).isEqualTo("my-unique-key");
        }

        @Test
        void shouldMapAllFieldsToCommand() {
            AuthorizationId id = AuthorizationId.generate();
            when(authorizeTransaction.execute(any()))
                    .thenReturn(AuthorizationResult.approved(id));

            String cardId = UUID.randomUUID().toString();
            String accountId = UUID.randomUUID().toString();
            AuthorizationRequestDto request = new AuthorizationRequestDto(
                    cardId, accountId, "MERCHANT-XYZ",
                    new BigDecimal("99.99"), "BRL", "5411"
            );

            resource.authorize("key-789", request);

            ArgumentCaptor<AuthorizeTransactionCommand> captor =
                    ArgumentCaptor.forClass(AuthorizeTransactionCommand.class);
            verify(authorizeTransaction).execute(captor.capture());

            AuthorizeTransactionCommand cmd = captor.getValue();
            assertThat(cmd.cardId().value().toString()).isEqualTo(cardId);
            assertThat(cmd.accountId().value().toString()).isEqualTo(accountId);
            assertThat(cmd.merchantId().value()).isEqualTo("MERCHANT-XYZ");
            assertThat(cmd.amount().amount()).isEqualByComparingTo("99.99");
            assertThat(cmd.amount().currency()).isEqualTo("BRL");
            assertThat(cmd.mcc().value()).isEqualTo("5411");
        }
    }

    @Nested
    class Validation {

        @Test
        void shouldReturn400WhenIdempotencyKeyIsNull() {
            Response response = resource.authorize(null, validRequest());

            assertThat(response.getStatus()).isEqualTo(400);
        }

        @Test
        void shouldReturn400WhenIdempotencyKeyIsBlank() {
            Response response = resource.authorize("  ", validRequest());

            assertThat(response.getStatus()).isEqualTo(400);
        }
    }

    @Nested
    class DeclineScenarios {

        @Test
        void shouldReturnDeclinedForCardInactive() {
            AuthorizationId id = AuthorizationId.generate();
            when(authorizeTransaction.execute(any()))
                    .thenReturn(AuthorizationResult.declined(id, DeclineReason.CARD_INACTIVE));

            Response response = resource.authorize("key-1", validRequest());

            AuthorizationResponseDto body = (AuthorizationResponseDto) response.getEntity();
            assertThat(body.decision()).isEqualTo("DECLINED");
            assertThat(body.reasonCode()).isEqualTo("CARD_INACTIVE");
        }

        @Test
        void shouldReturnDeclinedForAccountInactive() {
            AuthorizationId id = AuthorizationId.generate();
            when(authorizeTransaction.execute(any()))
                    .thenReturn(AuthorizationResult.declined(id, DeclineReason.ACCOUNT_INACTIVE));

            Response response = resource.authorize("key-2", validRequest());

            AuthorizationResponseDto body = (AuthorizationResponseDto) response.getEntity();
            assertThat(body.decision()).isEqualTo("DECLINED");
            assertThat(body.reasonCode()).isEqualTo("ACCOUNT_INACTIVE");
        }
    }

    private AuthorizationRequestDto validRequest() {
        return new AuthorizationRequestDto(
                UUID.randomUUID().toString(),
                UUID.randomUUID().toString(),
                "MERCHANT-001",
                new BigDecimal("100.00"),
                "BRL",
                "5411"
        );
    }
}
