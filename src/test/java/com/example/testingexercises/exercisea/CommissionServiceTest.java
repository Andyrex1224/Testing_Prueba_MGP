
package com.example.testingexercises.exercisea;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class CommissionServiceTest {

    private final CommissionService service =
            new CommissionService(new CommissionRateProvider());
    @Test
    void shouldCalculateBasicCommission() {

        BigDecimal result = service.calculate(
                new BigDecimal("500.00"),
                CommissionTier.BASIC
        );

        assertEquals(
                new BigDecimal("10.00"),
                result
        );
    }

    @Test
    void shouldCalculateSilverCommission() {

        BigDecimal result = service.calculate(
                new BigDecimal("2000.00"),
                CommissionTier.SILVER
        );

        assertEquals(
                new BigDecimal("30.00"),
                result
        );
    }

    @Test
    void shouldCalculateGoldCommission() {

        BigDecimal result = service.calculate(
                new BigDecimal("5000.00"),
                CommissionTier.GOLD
        );

        assertEquals(
                new BigDecimal("50.00"),
                result
        );
    }

    @Test
    void shouldRejectNegativeAmount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculate(
                        new BigDecimal("-100.00"),
                        CommissionTier.BASIC
                )
        );
    }

    @Test
    void shouldAcceptZeroAmount() {
        BigDecimal result = service.calculate(
                BigDecimal.ZERO,
                CommissionTier.BASIC
        );

        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldRoundCommission() {
        BigDecimal result = service.calculate(
                new BigDecimal("1.50"),
                CommissionTier.SILVER
        );

        assertEquals(new BigDecimal("0.02"), result);
    }

    @Test
    void shouldRoundHalfUp() {
        BigDecimal result = service.calculate(
                new BigDecimal("0.50"),
                CommissionTier.GOLD
        );

        assertEquals(new BigDecimal("0.01"), result);
    }

    @Test
    void shouldCalculateCommissionWithMockito() {

        CommissionRateProvider mockProvider =
                mock(CommissionRateProvider.class);

        when(mockProvider.getRate(CommissionTier.BASIC))
                .thenReturn(new BigDecimal("0.04"));

        CommissionService mockService =
                new CommissionService(mockProvider);

        BigDecimal result = mockService.calculate(
                new BigDecimal("100.00"),
                CommissionTier.BASIC
        );

        assertEquals(new BigDecimal("4.00"), result);

        verify(mockProvider).getRate(CommissionTier.BASIC);
    }
}
