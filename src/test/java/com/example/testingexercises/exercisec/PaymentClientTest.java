package com.example.testingexercises.exercisec;

import com.github.tomakehurst.wiremock.WireMockServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.*;

class PaymentClientTest {

    private WireMockServer wireMockServer;
    private PaymentClient client;

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(
                options().dynamicPort()
        );

        wireMockServer.start();

        client = new PaymentClient(
                wireMockServer.baseUrl()
        );
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void shouldAuthorizePayment() {

        wireMockServer.stubFor(
                post(urlEqualTo("/payments/authorize"))
                        .withRequestBody(equalToJson("""
                                {
                                    "transactionId": "TX001",
                                    "amount": 150.00,
                                    "currency": "USD"
                                }
                                """))
                        .willReturn(okJson("""
                                {
                                    "authorized": true,
                                    "authorizationId": "AUTH001"
                                }
                                """))
        );

        PaymentClient.PaymentRequest request =
                new PaymentClient.PaymentRequest(
                        "TX001",
                        new BigDecimal("150.00"),
                        "USD"
                );

        PaymentClient.PaymentResponse response =
                client.authorize(request);

        assertTrue(response.authorized());
        assertEquals("AUTH001", response.authorizationId());

        wireMockServer.verify(1,
                postRequestedFor(
                        urlEqualTo("/payments/authorize")
                )
        );
    }

    @Test
    void shouldRejectPayment() {

        wireMockServer.stubFor(
                post(urlEqualTo("/payments/authorize"))
                        .willReturn(okJson("""
                                {
                                    "authorized": false,
                                    "authorizationId": null
                                }
                                """))
        );

        PaymentClient.PaymentRequest request =
                new PaymentClient.PaymentRequest(
                        "TX002",
                        new BigDecimal("500.00"),
                        "USD"
                );

        PaymentClient.PaymentResponse response =
                client.authorize(request);

        assertFalse(response.authorized());
        assertNull(response.authorizationId());
    }

    @Test
    void shouldHandleServerError() {

        wireMockServer.stubFor(
                post(urlEqualTo("/payments/authorize"))
                        .willReturn(aResponse()
                                .withStatus(500))
        );

        PaymentClient.PaymentRequest request =
                new PaymentClient.PaymentRequest(
                        "TX003",
                        new BigDecimal("100.00"),
                        "USD"
                );

        RestClientResponseException exception =
                assertThrows(
                        RestClientResponseException.class,
                        () -> client.authorize(request)
                );

        assertEquals(500,
                exception.getStatusCode().value());
    }
}