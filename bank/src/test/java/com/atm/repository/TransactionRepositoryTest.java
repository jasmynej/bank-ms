package com.atm.repository;

import com.atm.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for TransactionRepository
 * Tests JPA queries and transaction history retrieval
 */
@DataJpaTest
@DisplayName("Transaction Repository Tests")
class TransactionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    @DisplayName("Should save and retrieve transaction")
    void shouldSaveAndRetrieveTransaction() {
        // Given
        Transaction transaction = new Transaction();
        transaction.setAccountNumber("1234567890");
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(new BigDecimal("1000.00"));
        transaction.setBalanceAfter(new BigDecimal("1000.00"));
        transaction.setDescription("Initial deposit");

        // When
        Transaction saved = entityManager.persistAndFlush(transaction);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getAccountNumber()).isEqualTo("1234567890");
        assertThat(saved.getType()).isEqualTo(Transaction.TransactionType.DEPOSIT);
        assertThat(saved.getAmount()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(saved.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Should find transactions by account number ordered by timestamp desc")
    void shouldFindTransactionsByAccountNumberOrderedByTimestampDesc() throws InterruptedException {
        // Given
        Transaction t1 = new Transaction();
        t1.setAccountNumber("1234567890");
        t1.setType(Transaction.TransactionType.DEPOSIT);
        t1.setAmount(new BigDecimal("1000.00"));
        t1.setBalanceAfter(new BigDecimal("1000.00"));
        t1.setDescription("Initial deposit");
        entityManager.persistAndFlush(t1);

        Thread.sleep(10); // Ensure different timestamps

        Transaction t2 = new Transaction();
        t2.setAccountNumber("1234567890");
        t2.setType(Transaction.TransactionType.WITHDRAWAL);
        t2.setAmount(new BigDecimal("100.00"));
        t2.setBalanceAfter(new BigDecimal("900.00"));
        t2.setDescription("ATM withdrawal");
        entityManager.persistAndFlush(t2);

        Thread.sleep(10);

        Transaction t3 = new Transaction();
        t3.setAccountNumber("1234567890");
        t3.setType(Transaction.TransactionType.DEPOSIT);
        t3.setAmount(new BigDecimal("500.00"));
        t3.setBalanceAfter(new BigDecimal("1400.00"));
        t3.setDescription("ATM deposit");
        entityManager.persistAndFlush(t3);

        // When
        List<Transaction> transactions = transactionRepository
                .findByAccountNumberOrderByTimestampDesc("1234567890");

        // Then
        assertThat(transactions).hasSize(3);
        assertThat(transactions.get(0).getType()).isEqualTo(Transaction.TransactionType.DEPOSIT);
        assertThat(transactions.get(0).getDescription()).isEqualTo("ATM deposit");
        assertThat(transactions.get(1).getType()).isEqualTo(Transaction.TransactionType.WITHDRAWAL);
        assertThat(transactions.get(2).getType()).isEqualTo(Transaction.TransactionType.DEPOSIT);
        assertThat(transactions.get(2).getDescription()).isEqualTo("Initial deposit");
    }

    @Test
    @DisplayName("Should return empty list for account with no transactions")
    void shouldReturnEmptyListForAccountWithNoTransactions() {
        List<Transaction> transactions = transactionRepository
                .findByAccountNumberOrderByTimestampDesc("9999999999");

        assertThat(transactions).isEmpty();
    }

    @Test
    @DisplayName("Should handle different transaction types")
    void shouldHandleDifferentTransactionTypes() {
        // Given
        Transaction deposit = new Transaction();
        deposit.setAccountNumber("1234567890");
        deposit.setType(Transaction.TransactionType.DEPOSIT);
        deposit.setAmount(new BigDecimal("1000.00"));
        deposit.setBalanceAfter(new BigDecimal("1000.00"));
        deposit.setDescription("Deposit");

        Transaction withdrawal = new Transaction();
        withdrawal.setAccountNumber("1234567890");
        withdrawal.setType(Transaction.TransactionType.WITHDRAWAL);
        withdrawal.setAmount(new BigDecimal("100.00"));
        withdrawal.setBalanceAfter(new BigDecimal("900.00"));
        withdrawal.setDescription("Withdrawal");

        Transaction balanceInquiry = new Transaction();
        balanceInquiry.setAccountNumber("1234567890");
        balanceInquiry.setType(Transaction.TransactionType.BALANCE_INQUIRY);
        balanceInquiry.setAmount(BigDecimal.ZERO);
        balanceInquiry.setBalanceAfter(new BigDecimal("900.00"));
        balanceInquiry.setDescription("Balance inquiry");

        Transaction pinChange = new Transaction();
        pinChange.setAccountNumber("1234567890");
        pinChange.setType(Transaction.TransactionType.PIN_CHANGE);
        pinChange.setAmount(BigDecimal.ZERO);
        pinChange.setBalanceAfter(new BigDecimal("900.00"));
        pinChange.setDescription("PIN changed");

        entityManager.persistAndFlush(deposit);
        entityManager.persistAndFlush(withdrawal);
        entityManager.persistAndFlush(balanceInquiry);
        entityManager.persistAndFlush(pinChange);

        // When
        List<Transaction> transactions = transactionRepository
                .findByAccountNumberOrderByTimestampDesc("1234567890");

        // Then
        assertThat(transactions).hasSize(4);
        assertThat(transactions).extracting(Transaction::getType)
                .containsExactlyInAnyOrder(
                        Transaction.TransactionType.DEPOSIT,
                        Transaction.TransactionType.WITHDRAWAL,
                        Transaction.TransactionType.BALANCE_INQUIRY,
                        Transaction.TransactionType.PIN_CHANGE
                );
    }

    @Test
    @DisplayName("Should isolate transactions by account number")
    void shouldIsolateTransactionsByAccountNumber() {
        // Given - Account 1 transactions
        Transaction t1 = new Transaction();
        t1.setAccountNumber("1111111111");
        t1.setType(Transaction.TransactionType.DEPOSIT);
        t1.setAmount(new BigDecimal("1000.00"));
        t1.setBalanceAfter(new BigDecimal("1000.00"));
        t1.setDescription("Account 1 deposit");
        entityManager.persistAndFlush(t1);

        // Given - Account 2 transactions
        Transaction t2 = new Transaction();
        t2.setAccountNumber("2222222222");
        t2.setType(Transaction.TransactionType.DEPOSIT);
        t2.setAmount(new BigDecimal("2000.00"));
        t2.setBalanceAfter(new BigDecimal("2000.00"));
        t2.setDescription("Account 2 deposit");
        entityManager.persistAndFlush(t2);

        // When
        List<Transaction> account1Transactions = transactionRepository
                .findByAccountNumberOrderByTimestampDesc("1111111111");
        List<Transaction> account2Transactions = transactionRepository
                .findByAccountNumberOrderByTimestampDesc("2222222222");

        // Then
        assertThat(account1Transactions).hasSize(1);
        assertThat(account1Transactions.get(0).getDescription()).isEqualTo("Account 1 deposit");

        assertThat(account2Transactions).hasSize(1);
        assertThat(account2Transactions.get(0).getDescription()).isEqualTo("Account 2 deposit");
    }

    @Test
    @DisplayName("Should set timestamp automatically on persist")
    void shouldSetTimestampAutomaticallyOnPersist() {
        // Given
        Transaction transaction = new Transaction();
        transaction.setAccountNumber("1234567890");
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(new BigDecimal("1000.00"));
        transaction.setBalanceAfter(new BigDecimal("1000.00"));
        transaction.setDescription("Test");

        // When
        Transaction saved = entityManager.persistAndFlush(transaction);

        // Then
        assertThat(saved.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Should handle large transaction amounts")
    void shouldHandleLargeTransactionAmounts() {
        // Given
        Transaction transaction = new Transaction();
        transaction.setAccountNumber("1234567890");
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(new BigDecimal("999999999.99"));
        transaction.setBalanceAfter(new BigDecimal("999999999.99"));
        transaction.setDescription("Large deposit");

        // When
        Transaction saved = entityManager.persistAndFlush(transaction);

        // Then
        assertThat(saved.getAmount()).isEqualByComparingTo(new BigDecimal("999999999.99"));
    }

    @Test
    @DisplayName("Should handle decimal precision")
    void shouldHandleDecimalPrecision() {
        // Given
        Transaction transaction = new Transaction();
        transaction.setAccountNumber("1234567890");
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(new BigDecimal("0.01")); // One cent
        transaction.setBalanceAfter(new BigDecimal("1000.01"));
        transaction.setDescription("Penny deposit");

        // When
        Transaction saved = entityManager.persistAndFlush(transaction);

        // Then
        assertThat(saved.getAmount()).isEqualByComparingTo(new BigDecimal("0.01"));
        assertThat(saved.getBalanceAfter()).isEqualByComparingTo(new BigDecimal("1000.01"));
    }
}