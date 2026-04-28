package com.atm.service;

import com.atm.dto.*;
import com.atm.exception.AtmException;
import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.repository.AccountRepository;
import com.atm.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for AtmService
 * Tests all business logic, validations, and edge cases
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ATM Service Integration Tests")
class AtmServiceIntegrationTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AtmService atmService;

    private Account testAccount;
    private AccountRequest accountRequest;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setAccountNumber("1234567890");
        testAccount.setAccountHolderName("John Doe");
        testAccount.setPin("1234");
        testAccount.setBalance(new BigDecimal("1000.00"));
        testAccount.setActive(true);
        testAccount.setCreatedAt(LocalDateTime.now());
        testAccount.setUpdatedAt(LocalDateTime.now());

        accountRequest = new AccountRequest();
        accountRequest.setAccountHolderName("John Doe");
        accountRequest.setPin("1234");
        accountRequest.setInitialDeposit(new BigDecimal("1000.00"));
    }

    // ==================== CREATE ACCOUNT TESTS ====================

    @Test
    @DisplayName("Should create account successfully")
    void shouldCreateAccountSuccessfully() {
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        AccountResponse response = atmService.createAccount(accountRequest);

        assertThat(response).isNotNull();
        assertThat(response.getAccountHolderName()).isEqualTo("John Doe");
        assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(response.getMessage()).contains("successfully");

        verify(accountRepository).save(any(Account.class));
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Should generate unique account number")
    void shouldGenerateUniqueAccountNumber() {
        when(accountRepository.existsByAccountNumber(anyString()))
                .thenReturn(true, true, false); // First two exist, third is unique
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        AccountResponse response = atmService.createAccount(accountRequest);

        assertThat(response).isNotNull();
        verify(accountRepository, atLeast(3)).existsByAccountNumber(anyString());
    }

    @Test
    @DisplayName("Should record initial deposit transaction")
    void shouldRecordInitialDepositTransaction() {
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        atmService.createAccount(accountRequest);

        verify(transactionRepository).save(argThat(transaction ->
                transaction.getType() == Transaction.TransactionType.DEPOSIT &&
                        transaction.getAmount().compareTo(new BigDecimal("1000.00")) == 0 &&
                        transaction.getDescription().contains("Initial deposit")
        ));
    }

    // ==================== WITHDRAWAL TESTS ====================

    @Test
    @DisplayName("Should withdraw money successfully")
    void shouldWithdrawMoneySuccessfully() {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.withdraw(request);

        assertThat(response).isNotNull();
        assertThat(response.getMessage()).contains("successful");
        assertThat(response.getCurrentBalance()).isEqualByComparingTo(new BigDecimal("900.00"));
        assertThat(response.getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(response.getTransactionType()).isEqualTo("WITHDRAWAL");

        verify(accountRepository).save(argThat(account ->
                account.getBalance().compareTo(new BigDecimal("900.00")) == 0
        ));
    }

    @Test
    @DisplayName("Should reject withdrawal with insufficient funds")
    void shouldRejectWithdrawalWithInsufficientFunds() {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("2000.00")); // More than balance

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        assertThatThrownBy(() -> atmService.withdraw(request))
                .isInstanceOf(AtmException.class)
                .hasMessageContaining("Insufficient funds");

        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Should reject withdrawal with invalid PIN")
    void shouldRejectWithdrawalWithInvalidPin() {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("9999"); // Wrong PIN
        request.setAmount(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        assertThatThrownBy(() -> atmService.withdraw(request))
                .isInstanceOf(AtmException.class)
                .hasMessageContaining("Invalid PIN");
    }

    @Test
    @DisplayName("Should reject withdrawal from non-existent account")
    void shouldRejectWithdrawalFromNonExistentAccount() {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("9999999999");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("9999999999"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> atmService.withdraw(request))
                .isInstanceOf(AtmException.class)
                .hasMessageContaining("Account not found");
    }

    @Test
    @DisplayName("Should reject withdrawal from inactive account")
    void shouldRejectWithdrawalFromInactiveAccount() {
        testAccount.setActive(false);

        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        assertThatThrownBy(() -> atmService.withdraw(request))
                .isInstanceOf(AtmException.class)
                .hasMessageContaining("Account is inactive");
    }

    @Test
    @DisplayName("Should handle withdrawal of exact balance")
    void shouldHandleWithdrawalOfExactBalance() {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("1000.00")); // Exact balance

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.withdraw(request);

        assertThat(response.getCurrentBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // ==================== DEPOSIT TESTS ====================

    @Test
    @DisplayName("Should deposit money successfully")
    void shouldDepositMoneySuccessfully() {
        DepositRequest request = new DepositRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.deposit(request);

        assertThat(response).isNotNull();
        assertThat(response.getMessage()).contains("successful");
        assertThat(response.getCurrentBalance()).isEqualByComparingTo(new BigDecimal("1500.00"));
        assertThat(response.getTransactionType()).isEqualTo("DEPOSIT");

        verify(accountRepository).save(argThat(account ->
                account.getBalance().compareTo(new BigDecimal("1500.00")) == 0
        ));
    }

    @Test
    @DisplayName("Should record deposit transaction")
    void shouldRecordDepositTransaction() {
        DepositRequest request = new DepositRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        atmService.deposit(request);

        verify(transactionRepository).save(argThat(transaction ->
                transaction.getType() == Transaction.TransactionType.DEPOSIT &&
                        transaction.getAmount().compareTo(new BigDecimal("500.00")) == 0 &&
                        transaction.getBalanceAfter().compareTo(new BigDecimal("1500.00")) == 0
        ));
    }

    @Test
    @DisplayName("Should reject deposit with invalid PIN")
    void shouldRejectDepositWithInvalidPin() {
        DepositRequest request = new DepositRequest();
        request.setAccountNumber("1234567890");
        request.setPin("9999");
        request.setAmount(new BigDecimal("500.00"));

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        assertThatThrownBy(() -> atmService.deposit(request))
                .isInstanceOf(AtmException.class)
                .hasMessageContaining("Invalid PIN");
    }

    // ==================== BALANCE INQUIRY TESTS ====================

    @Test
    @DisplayName("Should check balance successfully")
    void shouldCheckBalanceSuccessfully() {
        BalanceInquiryRequest request = new BalanceInquiryRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.checkBalance(request);

        assertThat(response).isNotNull();
        assertThat(response.getCurrentBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
        assertThat(response.getTransactionType()).isEqualTo("BALANCE_INQUIRY");
        assertThat(response.getAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should record balance inquiry transaction")
    void shouldRecordBalanceInquiryTransaction() {
        BalanceInquiryRequest request = new BalanceInquiryRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        atmService.checkBalance(request);

        verify(transactionRepository).save(argThat(transaction ->
                transaction.getType() == Transaction.TransactionType.BALANCE_INQUIRY &&
                        transaction.getAmount().compareTo(BigDecimal.ZERO) == 0
        ));
    }

    // ==================== PIN CHANGE TESTS ====================

    @Test
    @DisplayName("Should change PIN successfully")
    void shouldChangePinSuccessfully() {
        PinChangeRequest request = new PinChangeRequest();
        request.setAccountNumber("1234567890");
        request.setCurrentPin("1234");
        request.setNewPin("5678");

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.changePin(request);

        assertThat(response).isNotNull();
        assertThat(response.getMessage()).contains("PIN changed successfully");
        assertThat(response.getTransactionType()).isEqualTo("PIN_CHANGE");

        verify(accountRepository).save(argThat(account ->
                account.getPin().equals("5678")
        ));
    }

    @Test
    @DisplayName("Should reject PIN change with wrong current PIN")
    void shouldRejectPinChangeWithWrongCurrentPin() {
        PinChangeRequest request = new PinChangeRequest();
        request.setAccountNumber("1234567890");
        request.setCurrentPin("9999"); // Wrong current PIN
        request.setNewPin("5678");

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        assertThatThrownBy(() -> atmService.changePin(request))
                .isInstanceOf(AtmException.class)
                .hasMessageContaining("Invalid PIN");

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    @DisplayName("Should record PIN change transaction")
    void shouldRecordPinChangeTransaction() {
        PinChangeRequest request = new PinChangeRequest();
        request.setAccountNumber("1234567890");
        request.setCurrentPin("1234");
        request.setNewPin("5678");

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        atmService.changePin(request);

        verify(transactionRepository).save(argThat(transaction ->
                transaction.getType() == Transaction.TransactionType.PIN_CHANGE &&
                        transaction.getDescription().contains("PIN changed")
        ));
    }

    // ==================== TRANSACTION HISTORY TESTS ====================

    @Test
    @DisplayName("Should get transaction history successfully")
    void shouldGetTransactionHistorySuccessfully() {
        Transaction t1 = new Transaction();
        t1.setId(1L);
        t1.setAccountNumber("1234567890");
        t1.setType(Transaction.TransactionType.DEPOSIT);
        t1.setAmount(new BigDecimal("1000.00"));
        t1.setBalanceAfter(new BigDecimal("1000.00"));

        Transaction t2 = new Transaction();
        t2.setId(2L);
        t2.setAccountNumber("1234567890");
        t2.setType(Transaction.TransactionType.WITHDRAWAL);
        t2.setAmount(new BigDecimal("100.00"));
        t2.setBalanceAfter(new BigDecimal("900.00"));

        List<Transaction> transactions = Arrays.asList(t2, t1);

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(transactionRepository.findByAccountNumberOrderByTimestampDesc("1234567890"))
                .thenReturn(transactions);

        List<Transaction> result = atmService.getTransactionHistory("1234567890", "1234");

        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getType()).isEqualTo(Transaction.TransactionType.WITHDRAWAL);
        assertThat(result.get(1).getType()).isEqualTo(Transaction.TransactionType.DEPOSIT);
    }

    @Test
    @DisplayName("Should reject transaction history with invalid PIN")
    void shouldRejectTransactionHistoryWithInvalidPin() {
        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        assertThatThrownBy(() -> atmService.getTransactionHistory("1234567890", "9999"))
                .isInstanceOf(AtmException.class)
                .hasMessageContaining("Invalid PIN");
    }

    @Test
    @DisplayName("Should return empty list for account with no transactions")
    void shouldReturnEmptyListForAccountWithNoTransactions() {
        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(transactionRepository.findByAccountNumberOrderByTimestampDesc("1234567890"))
                .thenReturn(Arrays.asList());

        List<Transaction> result = atmService.getTransactionHistory("1234567890", "1234");

        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    // ==================== EDGE CASES AND BOUNDARY TESTS ====================

    @Test
    @DisplayName("Should handle very large deposit amounts")
    void shouldHandleVeryLargeDepositAmounts() {
        DepositRequest request = new DepositRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("999999999.99"));

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.deposit(request);

        assertThat(response.getCurrentBalance())
                .isEqualByComparingTo(new BigDecimal("1000000999.99"));
    }

    @Test
    @DisplayName("Should handle decimal precision correctly")
    void shouldHandleDecimalPrecisionCorrectly() {
        DepositRequest request = new DepositRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("0.01")); // One cent

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.deposit(request);

        assertThat(response.getCurrentBalance())
                .isEqualByComparingTo(new BigDecimal("1000.01"));
    }

    @Test
    @DisplayName("Should handle account number with leading zeros")
    void shouldHandleAccountNumberWithLeadingZeros() {
        testAccount.setAccountNumber("0000000123");

        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("0000000123");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("0000000123"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        TransactionResponse response = atmService.withdraw(request);

        assertThat(response).isNotNull();
        assertThat(response.getCurrentBalance()).isEqualByComparingTo(new BigDecimal("900.00"));
    }
}