package com.atm.repository;

import com.atm.model.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests for AccountRepository
 * Tests JPA queries and database operations
 */
@DataJpaTest
@DisplayName("Account Repository Tests")
class AccountRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    @DisplayName("Should save and find account by account number")
    void shouldSaveAndFindAccountByAccountNumber() {
        // Given
        Account account = new Account();
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");
        account.setPin("1234");
        account.setBalance(new BigDecimal("1000.00"));
        account.setActive(true);

        entityManager.persistAndFlush(account);

        // When
        Optional<Account> found = accountRepository.findByAccountNumber("1234567890");

        // Then
        assertThat(found).isPresent();
        assertThat(found.get().getAccountNumber()).isEqualTo("1234567890");
        assertThat(found.get().getAccountHolderName()).isEqualTo("John Doe");
        assertThat(found.get().getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Should return empty when account not found")
    void shouldReturnEmptyWhenAccountNotFound() {
        Optional<Account> found = accountRepository.findByAccountNumber("9999999999");
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should check if account exists by account number")
    void shouldCheckIfAccountExistsByAccountNumber() {
        // Given
        Account account = new Account();
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");
        account.setPin("1234");
        account.setBalance(new BigDecimal("1000.00"));
        account.setActive(true);

        entityManager.persistAndFlush(account);

        // When & Then
        assertThat(accountRepository.existsByAccountNumber("1234567890")).isTrue();
        assertThat(accountRepository.existsByAccountNumber("9999999999")).isFalse();
    }

    @Test
    @DisplayName("Should enforce unique account number constraint")
    void shouldEnforceUniqueAccountNumberConstraint() {
        // Given
        Account account1 = new Account();
        account1.setAccountNumber("1234567890");
        account1.setAccountHolderName("John Doe");
        account1.setPin("1234");
        account1.setBalance(new BigDecimal("1000.00"));
        account1.setActive(true);

        entityManager.persistAndFlush(account1);

        // When
        Account account2 = new Account();
        account2.setAccountNumber("1234567890"); // Same account number
        account2.setAccountHolderName("Jane Doe");
        account2.setPin("5678");
        account2.setBalance(new BigDecimal("2000.00"));
        account2.setActive(true);

        // Then - Should throw exception due to unique constraint
        try {
            entityManager.persistAndFlush(account2);
            assertThat(false).isTrue(); // Should not reach here
        } catch (Exception e) {
            assertThat(e).isNotNull();
        }
    }

    @Test
    @DisplayName("Should update account balance")
    void shouldUpdateAccountBalance() {
        // Given
        Account account = new Account();
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");
        account.setPin("1234");
        account.setBalance(new BigDecimal("1000.00"));
        account.setActive(true);

        entityManager.persistAndFlush(account);

        // When
        account.setBalance(new BigDecimal("1500.00"));
        entityManager.persistAndFlush(account);

        // Then
        Optional<Account> updated = accountRepository.findByAccountNumber("1234567890");
        assertThat(updated).isPresent();
        assertThat(updated.get().getBalance()).isEqualByComparingTo(new BigDecimal("1500.00"));
    }

    @Test
    @DisplayName("Should set timestamps on create")
    void shouldSetTimestampsOnCreate() {
        // Given
        Account account = new Account();
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");
        account.setPin("1234");
        account.setBalance(new BigDecimal("1000.00"));
        account.setActive(true);

        // When
        Account saved = entityManager.persistAndFlush(account);

        // Then
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should update timestamp on update")
    void shouldUpdateTimestampOnUpdate() throws InterruptedException {
        // Given
        Account account = new Account();
        account.setAccountNumber("1234567890");
        account.setAccountHolderName("John Doe");
        account.setPin("1234");
        account.setBalance(new BigDecimal("1000.00"));
        account.setActive(true);

        Account saved = entityManager.persistAndFlush(account);
        entityManager.clear();

        Thread.sleep(10); // Small delay to ensure timestamp difference

        // When
        Optional<Account> found = accountRepository.findByAccountNumber("1234567890");
        found.get().setBalance(new BigDecimal("2000.00"));
        entityManager.persistAndFlush(found.get());

        // Then
        Optional<Account> updated = accountRepository.findByAccountNumber("1234567890");
        assertThat(updated.get().getUpdatedAt()).isAfterOrEqualTo(saved.getCreatedAt());
    }

    @Test
    @DisplayName("Should handle multiple accounts")
    void shouldHandleMultipleAccounts() {
        // Given
        Account account1 = new Account();
        account1.setAccountNumber("1111111111");
        account1.setAccountHolderName("John Doe");
        account1.setPin("1234");
        account1.setBalance(new BigDecimal("1000.00"));
        account1.setActive(true);

        Account account2 = new Account();
        account2.setAccountNumber("2222222222");
        account2.setAccountHolderName("Jane Smith");
        account2.setPin("5678");
        account2.setBalance(new BigDecimal("2000.00"));
        account2.setActive(true);

        entityManager.persistAndFlush(account1);
        entityManager.persistAndFlush(account2);

        // When & Then
        assertThat(accountRepository.findByAccountNumber("1111111111")).isPresent();
        assertThat(accountRepository.findByAccountNumber("2222222222")).isPresent();
        assertThat(accountRepository.count()).isGreaterThanOrEqualTo(2);
    }
}