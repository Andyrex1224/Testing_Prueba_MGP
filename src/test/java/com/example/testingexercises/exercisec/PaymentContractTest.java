package com.example.testingexercises.exercisec;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTest;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.annotations.Pact;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@PactConsumerTest
@PactTestFor(
        providerName = "PaymentProvider",
        pactVersion = PactSpecVersion.V3
)
class PaymentContractTest {

    @Pact(consumer = "PaymentConsumer")
    public RequestResponsePact createPact(
            PactDslWithProvider builder) {

        return builder
                .uponReceiving("Authorize payment")
                .path("/payments/authorize")
                .method("POST")
                .headers(Map.of(
                        "Content-Type", "application/json"))
                .body("""
                        {
                            "transactionId": "TX001",
                            "amount": 150.00,
                            "currency": "USD"
                        }
                        """)
                .willRespondWith()
                .status(200)
                .headers(Map.of(
                        "Content-Type", "application/json"))
                .body("""
                        {
                            "authorized": true,
                            "authorizationId": "AUTH001"
                        }
                        """)
                .toPact();
    }

    @Test
    void shouldAuthorizePayment(MockServer mockServer) {

        PaymentClient client =
                new PaymentClient(mockServer.getUrl());

        PaymentClient.PaymentRequest request =
                new PaymentClient.PaymentRequest(
                        "TX001",
                        new BigDecimal("150.00"),
                        "USD"
                );

        PaymentClient.PaymentResponse response =
                client.authorize(request);

        assertNotNull(response);
        assertTrue(response.authorized());
        assertEquals("AUTH001", response.authorizationId());
    }
}