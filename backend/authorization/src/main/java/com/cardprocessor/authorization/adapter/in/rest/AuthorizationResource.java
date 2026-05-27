package com.cardprocessor.authorization.adapter.in.rest;

import com.cardprocessor.authorization.adapter.in.rest.dto.AuthorizationRequestDto;
import com.cardprocessor.authorization.adapter.in.rest.dto.AuthorizationResponseDto;
import com.cardprocessor.authorization.application.port.in.AuthorizationResult;
import com.cardprocessor.authorization.application.port.in.AuthorizeTransactionPort;
import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.model.AccountId;
import com.cardprocessor.authorization.domain.model.CardId;
import com.cardprocessor.authorization.domain.model.MCC;
import com.cardprocessor.authorization.domain.model.MerchantId;
import com.cardprocessor.shared.domain.IdempotencyKey;
import com.cardprocessor.shared.domain.Money;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.time.Instant;

/**
 * REST adapter — inbound driving port for the authorization use case.
 */
@Path("/v1/authorizations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Authorization", description = "Credit card transaction authorization")
public class AuthorizationResource {

    private final AuthorizeTransactionPort authorizeTransaction;

    @Inject
    public AuthorizationResource(AuthorizeTransactionPort authorizeTransaction) {
        this.authorizeTransaction = authorizeTransaction;
    }

    @POST
    @Operation(
            summary = "Authorize credit card transaction",
            operationId = "authorizeTransaction"
    )
    @APIResponse(
            responseCode = "200",
            description = "Authorization decision",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = AuthorizationResponseDto.class)
            )
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid request"
    )
    public Response authorize(
            @Parameter(
                    description = "Idempotency key to prevent duplicate processing",
                    required = true
            )
            @HeaderParam("Idempotency-Key") String idempotencyKey,
            @Valid AuthorizationRequestDto request
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponseDto("Idempotency-Key header is required"))
                    .build();
        }

        AuthorizeTransactionCommand command = toCommand(request, idempotencyKey);
        AuthorizationResult result = authorizeTransaction.execute(command);

        AuthorizationResponseDto response = toResponse(result);
        return Response.ok(response).build();
    }

    private AuthorizeTransactionCommand toCommand(AuthorizationRequestDto dto, String idempotencyKey) {
        return new AuthorizeTransactionCommand(
                CardId.of(dto.cardId()),
                AccountId.of(dto.accountId()),
                MerchantId.of(dto.merchantId()),
                Money.of(dto.amount(), dto.currency()),
                MCC.of(dto.mcc()),
                Instant.now(),
                IdempotencyKey.of(idempotencyKey)
        );
    }

    private AuthorizationResponseDto toResponse(AuthorizationResult result) {
        if (result.isApproved()) {
            return AuthorizationResponseDto.approved(result.authorizationId().toString());
        }
        String reasonCode = result.getDeclineReason()
                .map(Enum::name)
                .orElse(null);
        return AuthorizationResponseDto.declined(result.authorizationId().toString(), reasonCode);
    }

    /**
     * Simple error response DTO.
     */
    public record ErrorResponseDto(String message) {
    }
}
