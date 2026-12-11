package com.example.testingexercises.exercisea;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CommissionService {

    private final CommissionRateProvider rateProvider;

    public CommissionService(CommissionRateProvider rateProvider) {
        this.rateProvider = rateProvider;
    }

    public BigDecimal calculate(
            BigDecimal amount,
            CommissionTier tier) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        BigDecimal percentage = rateProvider.getRate(tier);

        return amount.multiply(percentage)
                .setScale(2, RoundingMode.HALF_UP);
    }
}