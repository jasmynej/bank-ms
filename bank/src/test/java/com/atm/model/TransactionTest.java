package com.atm.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Transaction entity
 * Tests entity lifecycle callbacks and transaction types
 */
@DisplayName("Transaction Entity Tests")
class TransactionTest {

    @Test
    @DisplayName("Should create transaction with all fields")
    void shouldCreateTransactionWithAllFields() {
        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setAccountNumber("1234567890");
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(new BigDecimal("1000.00"));
        transaction.setBalanceAfter(new BigDecimal("1000.00"));
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setDescription("Initial deposit");

        assertThat(transaction.getId()).isEqualTo(1L);
        assertThat(transaction.getAccountNumber()).isEqualTo("1234567890");
        assertThat(transaction.getType()).isEqualTo(Transaction.TransactionType.DEPOSIT);
        assertThat(transaction.getAmount()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(transaction.getBalanceAfter()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(transaction.getTimestamp()).isNotNull();
        assertThat(transaction.getDescription()).isEqualTo("Initial deposit");
    }

    @Test
    @DisplayName("Should set timestamp on onCreate")
    void shouldSetTimestampOnOnCreate() {
        Transaction transaction = new Transaction();
        transaction.setAccountNumber("1234567890");
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(new BigDecimal("1000.00"));
        transaction.setBalanceAfter(new BigDecimal("1000.00"));

        // Simulate @PrePersist
        transaction.onCreate();

        assertThat(transaction.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Should handle DEPOSIT transaction type")
    void shouldHandleDepositTransactionType() {
        Transaction transaction = new Transaction();
        transaction.setType(Transaction.TransactionType.DEPOSIT);

        assertThat(transaction.getType()).isEqualTo(Transaction.TransactionType.DEPOSIT);
        assertThat(transaction.getType().name()).isEqualTo("DEPOSIT");
    }

    @Test
    @DisplayName("Should handle WITHDRAWAL transaction type")
    void shouldHandleWithdrawalTransactionType() {
        Transaction transaction = new Transaction();
        transaction.setType(Transaction.TransactionType.WITHDRAWAL);

        assertThat(transaction.getType()).isEqualTo(Transaction.TransactionType.WITHDRAWAL);
        assertThat(transaction.getType().name()).isEqualTo("WITHDRAWAL");
    }

    @Test
    @DisplayName("Should handle BALANCE_INQUIRY transaction type")
    void shouldHandleBalanceInquiryTransactionType() {
        Transaction transaction = new Transaction();
        transaction.setType(Transaction.TransactionType.BALANCE_INQUIRY);

        assertThat(transaction.getType()).isEqualTo(Transaction.TransactionType.BALANCE_INQUIRY);
        assertThat(transaction.getType().name()).isEqualTo("BALANCE_INQUIRY");
    }

    @Test
    @DisplayName("Should handle PIN_CHANGE transaction type")
    void shouldHandlePinChangeTransactionType() {
        Transaction transaction = new Transaction();
        transaction.setType(Transaction.TransactionType.PIN_CHANGE);

        assertThat(transaction.getType()).isEqualTo(Transaction.TransactionType.PIN_CHANGE);
        assertThat(transaction.getType().name()).isEqualTo("PIN_CHANGE");
    }

    @Test
    @DisplayName("Should have all transaction types defined")
    void shouldHaveAllTransactionTypesDefined() {
        Transaction.TransactionType[] types = Transaction.TransactionType.values();

        assertThat(types).hasSize(4);
        assertThat(types).contains(
                Transaction.TransactionType.DEPOSIT,
                Transaction.TransactionType.WITHDRAWAL,
                Transaction.TransactionType.BALANCE_INQUIRY,
                Transaction.TransactionType.PIN_CHANGE
        );
    }

    @Test
    @DisplayName("Should handle zero amount transactions")
    void shouldHandleZeroAmountTransactions() {
        Transaction transaction = new Transaction();
        transaction.setType(Transaction.TransactionType.BALANCE_INQUIRY);
        transaction.setAmount(BigDecimal.ZERO);

        assertThat(transaction.getAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should handle large transaction amounts")
    void shouldHandleLargeTransactionAmounts() {
        Transaction transaction = new Transaction();
        transaction.setAmount(new BigDecimal("999999999.99"));
        transaction.setBalanceAfter(new BigDecimal("999999999.99"));

        assertThat(transaction.getAmount()).isEqualByComparingTo(new BigDecimal("999999999.99"));
        assertThat(transaction.getBalanceAfter()).isEqualByComparingTo(new BigDecimal("999999999.99"));
    }

    @Test
    @DisplayName("Should handle decimal precision")
    void shouldHandleDecimalPrecision() {
        Transaction transaction = new Transaction();
        transaction.setAmount(new BigDecimal("0.01"));
        transaction.setBalanceAfter(new BigDecimal("1000.01"));

        assertThat(transaction.getAmount()).isEqualByComparingTo(new BigDecimal("0.01"));
        assertThat(transaction.getBalanceAfter()).isEqualByComparingTo(new BigDecimal("1000.01"));
    }

    @Test
    @DisplayName("Should use Lombok generated equals and hashCode")
    void shouldUseLombokGeneratedEqualsAndHashCode() {
        Transaction t1 = new Transaction();
        t1.setId(1L);
        t1.setAccountNumber("1234567890");
        t1.setType(Transaction.TransactionType.DEPOSIT);
        t1.setAmount(new BigDecimal("1000.00"));

        Transaction t2 = new Transaction();
        t2.setId(1L);
        t2.setAccountNumber("1234567890");
        t2.setType(Transaction.TransactionType.DEPOSIT);
        t2.setAmount(new BigDecimal("1000.00"));

        assertThat(t1).isEqualTo(t2);
        assertThat(t1.hashCode()).isEqualTo(t2.hashCode());
    }

    @Test
    @DisplayName("Should use Lombok generated toString")
    void shouldUseLombokGeneratedToString() {
        Transaction transaction = new Transaction();
        transaction.setAccountNumber("1234567890");
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(new BigDecimal("1000.00"));

        String toString = transaction.toString();
        assertThat(toString).contains("1234567890");
        assertThat(toString).contains("DEPOSIT");
    }

    @Test
    @DisplayName("Should create transaction using all-args constructor")
    void shouldCreateTransactionUsingAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Transaction transaction = new Transaction(
                1L,
                "1234567890",
                Transaction.TransactionType.DEPOSIT,
                new BigDecimal("1000.00"),
                new BigDecimal("1000.00"),
                now,
                "Initial deposit"
        );

        assertThat(transaction.getId()).isEqualTo(1L);
        assertThat(transaction.getAccountNumber()).isEqualTo("1234567890");
        assertThat(transaction.getType()).isEqualTo(Transaction.TransactionType.DEPOSIT);
        assertThat(transaction.getAmount()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(transaction.getBalanceAfter()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(transaction.getTimestamp()).isEqualTo(now);
        assertThat(transaction.getDescription()).isEqualTo("Initial deposit");
    }

    @Test
    @DisplayName("Should create transaction using no-args constructor")
    void shouldCreateTransactionUsingNoArgsConstructor() {
        Transaction transaction = new Transaction();
        assertThat(transaction).isNotNull();
    }

    @Test
    @DisplayName("Should allow null description")
    void shouldAllowNullDescription() {
        Transaction transaction = new Transaction();
        transaction.setDescription(null);

        assertThat(transaction.getDescription()).isNull();
    }
}