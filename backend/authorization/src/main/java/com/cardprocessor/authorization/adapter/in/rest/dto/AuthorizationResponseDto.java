package com.cardprocessor.authorization.adapter.in.rest.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * REST response DTO for the authorization endpoint.
 * Maps to the OpenAPI AuthorizationResponse schema.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthorizationResponseDto(
        String authorizationId,
        String decision,
        String reasonCode
) {

    public static AuthorizationResponseDto approved(String authorizationId) {
        return new AuthorizationResponseDto(authorizationId, "APPROVED", null);
    }

    public static AuthorizationResponseDto declined(String authorizationId, String reasonCode) {
        return new AuthorizationResponseDto(authorizationId, "DECLINED", reasonCode);
    }
}
