package com.example.testingexercises.exercisec;

import org.springframework.web.client.RestClient;
import java.math.BigDecimal;

public class PaymentClient {

    private final RestClient restClient;

    public PaymentClient(String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public PaymentResponse authorize(
            PaymentRequest request) {

        return restClient.post()
                .uri("/payments/authorize")
                .body(request)
                .retrieve()
                .body(PaymentResponse.class);
    }

    public record PaymentRequest(
            String transactionId,
            BigDecimal amount,
            String currency) {
    }

    public record PaymentResponse(
            boolean authorized,
            String authorizationId) {
    }
}