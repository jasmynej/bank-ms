package com.atm.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Account entity
 * Tests entity lifecycle callbacks and field validations
 */
@DisplayName("Account Entity Tests")
class AccountTest {

    @Test
    @DisplayName("Should create account with all fields")
    void shouldCreateAccountWithAllFields() {
        Account account = new Account();
        account.setId(1L);
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");
        account.setPin("1234");
        account.setBalance(new BigDecimal("1000.00"));
        account.setActive(true);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());

        assertThat(account.getId()).isEqualTo(1L);
        assertThat(account.getAccountNumber()).isEqualTo("1234567890");
        assertThat(account.getAccountHolderName()).isEqualTo("John Doe");
        assertThat(account.getPin()).isEqualTo("1234");
        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(account.getActive()).isTrue();
        assertThat(account.getCreatedAt()).isNotNull();
        assertThat(account.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should set timestamps on onCreate")
    void shouldSetTimestampsOnOnCreate() {
        Account account = new Account();
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");
        account.setPin("1234");
        account.setBalance(new BigDecimal("1000.00"));

        // Simulate @PrePersist
        account.onCreate();

        assertThat(account.getCreatedAt()).isNotNull();
        assertThat(account.getUpdatedAt()).isNotNull();
        assertThat(account.getActive()).isTrue();
    }

    @Test
    @DisplayName("Should update timestamp on onUpdate")
    void shouldUpdateTimestampOnOnUpdate() throws InterruptedException {
        Account account = new Account();
        account.onCreate();

        LocalDateTime originalUpdatedAt = account.getUpdatedAt();
        Thread.sleep(10);

        // Simulate @PreUpdate
        account.onUpdate();

        assertThat(account.getUpdatedAt()).isAfter(originalUpdatedAt);
    }

    @Test
    @DisplayName("Should default active to true if null")
    void shouldDefaultActiveToTrueIfNull() {
        Account account = new Account();
        account.setActive(null);
        account.onCreate();

        assertThat(account.getActive()).isTrue();
    }

    @Test
    @DisplayName("Should preserve active status if already set")
    void shouldPreserveActiveStatusIfAlreadySet() {
        Account account = new Account();
        account.setActive(false);
        account.onCreate();

        assertThat(account.getActive()).isFalse();
    }

    @Test
    @DisplayName("Should use Lombok generated equals and hashCode")
    void shouldUseLombokGeneratedEqualsAndHashCode() {
        Account account1 = new Account();
        account1.setId(1L);
        account1.setAccountNumber("1234567890");
        account1.setAccountHolderName("John Doe");

        Account account2 = new Account();
        account2.setId(1L);
        account2.setAccountNumber("1234567890");
        account2.setAccountHolderName("John Doe");

        assertThat(account1).isEqualTo(account2);
        assertThat(account1.hashCode()).isEqualTo(account2.hashCode());
    }

    @Test
    @DisplayName("Should use Lombok generated toString")
    void shouldUseLombokGeneratedToString() {
        Account account = new Account();
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");

        String toString = account.toString();
        assertThat(toString).contains("1234567890");
        assertThat(toString).contains("John Doe");
    }

    @Test
    @DisplayName("Should handle zero balance")
    void shouldHandleZeroBalance() {
        Account account = new Account();
        account.setBalance(BigDecimal.ZERO);

        assertThat(account.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should handle large balance values")
    void shouldHandleLargeBalanceValues() {
        Account account = new Account();
        account.setBalance(new BigDecimal("999999999.99"));

        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("999999999.99"));
    }

    @Test
    @DisplayName("Should handle account number with leading zeros")
    void shouldHandleAccountNumberWithLeadingZeros() {
        Account account = new Account();
        account.setAccountNumber("0000000123");

        assertThat(account.getAccountNumber()).isEqualTo("0000000123");
    }

    @Test
    @DisplayName("Should create account using all-args constructor")
    void shouldCreateAccountUsingAllArgsConstructor() {
        LocalDateTime now = LocalDateTime.now();
        Account account = new Account(
                1L,
                "1234567890",
                "John Doe",
                "1234",
                new BigDecimal("1000.00"),
                now,
                now,
                true
        );

        assertThat(account.getId()).isEqualTo(1L);
        assertThat(account.getAccountNumber()).isEqualTo("1234567890");
        assertThat(account.getAccountHolderName()).isEqualTo("John Doe");
        assertThat(account.getPin()).isEqualTo("1234");
        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(account.getCreatedAt()).isEqualTo(now);
        assertThat(account.getUpdatedAt()).isEqualTo(now);
        assertThat(account.getActive()).isTrue();
    }

    @Test
    @DisplayName("Should create account using no-args constructor")
    void shouldCreateAccountUsingNoArgsConstructor() {
        Account account = new Account();
        assertThat(account).isNotNull();
    }
}