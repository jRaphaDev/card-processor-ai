package com.cardprocessor.authorization.adapter.in.rest;

import com.cardprocessor.authorization.application.port.in.AuthorizationResult;
import com.cardprocessor.authorization.application.port.in.AuthorizeTransactionPort;
import com.cardprocessor.authorization.domain.command.AuthorizeTransactionCommand;
import com.cardprocessor.authorization.domain.model.AuthorizationId;
import com.cardprocessor.authorization.domain.model.DeclineReason;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Integration test — verifies HTTP contract, serialization, and validation
 * through the Quarkus REST layer.
 */
@QuarkusTest
class AuthorizationResourceIT {

    @InjectMock
    AuthorizeTransactionPort authorizeTransaction;

    @Test
    void shouldReturn200WithApprovedDecision() {
        AuthorizationId id = AuthorizationId.of(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        when(authorizeTransaction.execute(any(AuthorizeTransactionCommand.class)))
                .thenReturn(AuthorizationResult.approved(id));

        given()
                .contentType("application/json")
                .header("Idempotency-Key", "key-001")
                .body("""
                        {
                            "cardId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                            "accountId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                            "merchantId": "MERCHANT-001",
                            "amount": 150.00,
                            "currency": "BRL",
                            "mcc": "5411"
                        }
                        """)
                .when()
                .post("/v1/authorizations")
                .then()
                .statusCode(200)
                .body("authorizationId", equalTo("11111111-1111-1111-1111-111111111111"))
                .body("decision", equalTo("APPROVED"))
                .body("reasonCode", nullValue());
    }

    @Test
    void shouldReturn200WithDeclinedDecision() {
        AuthorizationId id = AuthorizationId.of(UUID.fromString("22222222-2222-2222-2222-222222222222"));
        when(authorizeTransaction.execute(any(AuthorizeTransactionCommand.class)))
                .thenReturn(AuthorizationResult.declined(id, DeclineReason.INSUFFICIENT_LIMIT));

        given()
                .contentType("application/json")
                .header("Idempotency-Key", "key-002")
                .body("""
                        {
                            "cardId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                            "accountId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                            "merchantId": "MERCHANT-001",
                            "amount": 5000.00,
                            "currency": "BRL",
                            "mcc": "5411"
                        }
                        """)
                .when()
                .post("/v1/authorizations")
                .then()
                .statusCode(200)
                .body("authorizationId", equalTo("22222222-2222-2222-2222-222222222222"))
                .body("decision", equalTo("DECLINED"))
                .body("reasonCode", equalTo("INSUFFICIENT_LIMIT"));
    }

    @Test
    void shouldReturn400WhenIdempotencyKeyMissing() {
        given()
                .contentType("application/json")
                .body("""
                        {
                            "cardId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa",
                            "accountId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
                            "merchantId": "MERCHANT-001",
                            "amount": 100.00,
                            "currency": "BRL",
                            "mcc": "5411"
                        }
                        """)
                .when()
                .post("/v1/authorizations")
                .then()
                .statusCode(400)
                .body("message", equalTo("Idempotency-Key header is required"));
    }

    @Test
    void shouldReturn400WhenRequestBodyInvalid() {
        given()
                .contentType("application/json")
                .header("Idempotency-Key", "key-003")
                .body("""
                        {
                            "cardId": null,
                            "accountId": null,
                            "merchantId": "",
                            "amount": -10.00,
                            "currency": "XX",
                            "mcc": "99"
                        }
                        """)
                .when()
                .post("/v1/authorizations")
                .then()
                .statusCode(400)
                .body("errors", notNullValue());
    }

    @Test
    void shouldReturn400WhenBodyIsEmpty() {
        given()
                .contentType("application/json")
                .header("Idempotency-Key", "key-004")
                .body("{}")
                .when()
                .post("/v1/authorizations")
                .then()
                .statusCode(400)
                .body("errors", notNullValue());
    }
}
