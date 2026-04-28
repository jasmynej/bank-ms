package com.atm.service;

import com.atm.dto.*;
import com.atm.exception.AtmException;
import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.repository.AccountRepository;
import com.atm.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AtmService
 */
@ExtendWith(MockitoExtension.class)
class AtmServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AtmService atmService;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new Account();
        testAccount.setId(1L);
        testAccount.setAccountNumber("1234567890");
        testAccount.setAccountHolderName("Test User");
        testAccount.setPin("1234");
        testAccount.setBalance(new BigDecimal("1000.00"));
        testAccount.setActive(true);
    }

    @Test
    void testCreateAccount_Success() {
        // Arrange
        AccountRequest request = new AccountRequest(
                "Test User",
                "1234",
                new BigDecimal("1000.00")
        );

        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        AccountResponse response = atmService.createAccount(request);

        // Assert
        assertNotNull(response);
        assertEquals("Test User", response.getAccountHolderName());
        assertEquals(new BigDecimal("1000.00"), response.getBalance());
        verify(accountRepository, times(1)).save(any(Account.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testWithdraw_Success() {
        // Arrange
        WithdrawalRequest request = new WithdrawalRequest(
                "1234567890",
                "1234",
                new BigDecimal("100.00")
        );

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        TransactionResponse response = atmService.withdraw(request);

        // Assert
        assertNotNull(response);
        assertEquals("Withdrawal successful", response.getMessage());
        assertEquals(new BigDecimal("900.00"), response.getBalanceAfter());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void testWithdraw_InsufficientFunds() {
        // Arrange
        WithdrawalRequest request = new WithdrawalRequest(
                "1234567890",
                "1234",
                new BigDecimal("2000.00")
        );

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        // Act & Assert
        AtmException exception = assertThrows(AtmException.class, () -> {
            atmService.withdraw(request);
        });

        assertEquals("Insufficient funds", exception.getMessage());
    }

    @Test
    void testWithdraw_InvalidPin() {
        // Arrange
        WithdrawalRequest request = new WithdrawalRequest(
                "1234567890",
                "9999",
                new BigDecimal("100.00")
        );

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        // Act & Assert
        AtmException exception = assertThrows(AtmException.class, () -> {
            atmService.withdraw(request);
        });

        assertEquals("Invalid PIN", exception.getMessage());
    }

    @Test
    void testDeposit_Success() {
        // Arrange
        DepositRequest request = new DepositRequest(
                "1234567890",
                "1234",
                new BigDecimal("500.00")
        );

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        TransactionResponse response = atmService.deposit(request);

        // Assert
        assertNotNull(response);
        assertEquals("Deposit successful", response.getMessage());
        assertEquals(new BigDecimal("1500.00"), response.getBalanceAfter());
    }

    @Test
    void testCheckBalance_Success() {
        // Arrange
        BalanceInquiryRequest request = new BalanceInquiryRequest(
                "1234567890",
                "1234"
        );

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        TransactionResponse response = atmService.checkBalance(request);

        // Assert
        assertNotNull(response);
        assertEquals("Balance inquiry successful", response.getMessage());
        assertEquals(new BigDecimal("1000.00"), response.getBalanceAfter());
    }

    @Test
    void testChangePin_Success() {
        // Arrange
        PinChangeRequest request = new PinChangeRequest(
                "1234567890",
                "1234",
                "5678"
        );

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(testAccount);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        TransactionResponse response = atmService.changePin(request);

        // Assert
        assertNotNull(response);
        assertEquals("PIN changed successfully", response.getMessage());
        assertEquals("5678", testAccount.getPin());
    }

    @Test
    void testAccountNotFound() {
        // Arrange
        BalanceInquiryRequest request = new BalanceInquiryRequest(
                "9999999999",
                "1234"
        );

        when(accountRepository.findByAccountNumber("9999999999"))
                .thenReturn(Optional.empty());

        // Act & Assert
        AtmException exception = assertThrows(AtmException.class, () -> {
            atmService.checkBalance(request);
        });

        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void testInactiveAccount() {
        // Arrange
        testAccount.setActive(false);
        BalanceInquiryRequest request = new BalanceInquiryRequest(
                "1234567890",
                "1234"
        );

        when(accountRepository.findByAccountNumber("1234567890"))
                .thenReturn(Optional.of(testAccount));

        // Act & Assert
        AtmException exception = assertThrows(AtmException.class, () -> {
            atmService.checkBalance(request);
        });

        assertEquals("Account is inactive", exception.getMessage());
    }
}