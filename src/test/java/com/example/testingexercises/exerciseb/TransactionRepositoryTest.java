package com.example.testingexercises.exerciseb;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository repository;

    @Test
    void shouldFindTransactionsBetweenDates() {

        repository.save(new Transaction(
                new BigDecimal("100.00"),
                LocalDate.of(2026, 12, 1)));

        repository.save(new Transaction(
                new BigDecimal("200.00"),
                LocalDate.of(2026, 12, 5)));

        repository.save(new Transaction(
                new BigDecimal("300.00"),
                LocalDate.of(2026, 12, 10)));

        List<Transaction> result =
                repository.findByDateBetween(
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 5));

        assertEquals(2, result.size());
    }

    @Test
    void shouldReturnEmptyWhenNoTransactionsExist() {

        repository.save(new Transaction(
                new BigDecimal("100.00"),
                LocalDate.of(2026, 12, 1)));

        List<Transaction> result =
                repository.findByDateBetween(
                        LocalDate.of(2026, 12, 15),
                        LocalDate.of(2026, 12, 20));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindTransactionsOnSameDate() {

        repository.save(new Transaction(
                new BigDecimal("150.00"),
                LocalDate.of(2026, 12, 5)));

        List<Transaction> result =
                repository.findByDateBetween(
                        LocalDate.of(2026, 12, 5),
                        LocalDate.of(2026, 12, 5));

        assertEquals(1, result.size());
    }
}