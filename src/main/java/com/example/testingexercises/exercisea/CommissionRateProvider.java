package com.example.testingexercises.exercisea;

import java.math.BigDecimal;

public class CommissionRateProvider {

    public BigDecimal getRate(CommissionTier tier) {
        switch (tier) {
            case BASIC:
                return new BigDecimal("0.02");
            case SILVER:
                return new BigDecimal("0.015");
            case GOLD:
                return new BigDecimal("0.01");
            default:
                throw new IllegalArgumentException("Invalid tier");
        }
    }
}