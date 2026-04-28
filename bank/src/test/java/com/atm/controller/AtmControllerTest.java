package com.atm.controller;

import com.atm.dto.*;
import com.atm.model.Transaction;
import com.atm.service.AtmService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for AtmController
 * Tests all REST endpoints with valid and invalid inputs
 */
@WebMvcTest(AtmController.class)
@DisplayName("ATM Controller Tests")
class AtmControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AtmService atmService;

    private AccountRequest validAccountRequest;
    private AccountResponse accountResponse;
    private WithdrawalRequest withdrawalRequest;
    private DepositRequest depositRequest;
    private BalanceInquiryRequest balanceRequest;
    private PinChangeRequest pinChangeRequest;
    private TransactionResponse transactionResponse;

    @BeforeEach
    void setUp() {
        // Setup test data
        validAccountRequest = new AccountRequest();
        validAccountRequest.setAccountHolderName("John Doe");
        validAccountRequest.setPin("1234");
        validAccountRequest.setInitialDeposit(new BigDecimal("1000.00"));

        accountResponse = new AccountResponse(
                "1234567890",
                "John Doe",
                new BigDecimal("1000.00"),
                "Account created successfully"
        );

        withdrawalRequest = new WithdrawalRequest();
        withdrawalRequest.setAccountNumber("1234567890");
        withdrawalRequest.setPin("1234");
        withdrawalRequest.setAmount(new BigDecimal("100.00"));

        depositRequest = new DepositRequest();
        depositRequest.setAccountNumber("1234567890");
        depositRequest.setPin("1234");
        depositRequest.setAmount(new BigDecimal("500.00"));

        balanceRequest = new BalanceInquiryRequest();
        balanceRequest.setAccountNumber("1234567890");
        balanceRequest.setPin("1234");

        pinChangeRequest = new PinChangeRequest();
        pinChangeRequest.setAccountNumber("1234567890");
        pinChangeRequest.setCurrentPin("1234");
        pinChangeRequest.setNewPin("5678");

        transactionResponse = new TransactionResponse(
                "Operation successful",
                new BigDecimal("900.00"),
                "WITHDRAWAL",
                new BigDecimal("100.00")
        );
    }

    @Test
    @DisplayName("Should create account successfully")
    void shouldCreateAccountSuccessfully() throws Exception {
        when(atmService.createAccount(any(AccountRequest.class)))
                .thenReturn(accountResponse);

        mockMvc.perform(post("/api/atm/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validAccountRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("1234567890"))
                .andExpect(jsonPath("$.accountHolderName").value("John Doe"))
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.message").value("Account created successfully"));
    }

    @Test
    @DisplayName("Should reject account creation with invalid data")
    void shouldRejectInvalidAccountCreation() throws Exception {
        AccountRequest invalidRequest = new AccountRequest();
        // Missing required fields

        mockMvc.perform(post("/api/atm/account")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should withdraw money successfully")
    void shouldWithdrawMoneySuccessfully() throws Exception {
        when(atmService.withdraw(any(WithdrawalRequest.class)))
                .thenReturn(transactionResponse);

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(withdrawalRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Operation successful"))
                .andExpect(jsonPath("$.currentBalance").value(900.00))
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"))
                .andExpect(jsonPath("$.amount").value(100.00));
    }

    @Test
    @DisplayName("Should reject withdrawal with negative amount")
    void shouldRejectNegativeWithdrawal() throws Exception {
        withdrawalRequest.setAmount(new BigDecimal("-100.00"));

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(withdrawalRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should deposit money successfully")
    void shouldDepositMoneySuccessfully() throws Exception {
        TransactionResponse depositResponse = new TransactionResponse(
                "Deposit successful",
                new BigDecimal("1500.00"),
                "DEPOSIT",
                new BigDecimal("500.00")
        );

        when(atmService.deposit(any(DepositRequest.class)))
                .thenReturn(depositResponse);

        mockMvc.perform(post("/api/atm/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(depositRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Deposit successful"))
                .andExpect(jsonPath("$.currentBalance").value(1500.00))
                .andExpect(jsonPath("$.transactionType").value("DEPOSIT"));
    }

    @Test
    @DisplayName("Should check balance successfully")
    void shouldCheckBalanceSuccessfully() throws Exception {
        TransactionResponse balanceResponse = new TransactionResponse(
                "Balance inquiry successful",
                new BigDecimal("1000.00"),
                "BALANCE_INQUIRY",
                BigDecimal.ZERO
        );

        when(atmService.checkBalance(any(BalanceInquiryRequest.class)))
                .thenReturn(balanceResponse);

        mockMvc.perform(post("/api/atm/balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(balanceRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Balance inquiry successful"))
                .andExpect(jsonPath("$.currentBalance").value(1000.00));
    }

    @Test
    @DisplayName("Should change PIN successfully")
    void shouldChangePinSuccessfully() throws Exception {
        TransactionResponse pinResponse = new TransactionResponse(
                "PIN changed successfully",
                new BigDecimal("1000.00"),
                "PIN_CHANGE",
                BigDecimal.ZERO
        );

        when(atmService.changePin(any(PinChangeRequest.class)))
                .thenReturn(pinResponse);

        mockMvc.perform(post("/api/atm/change-pin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(pinChangeRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("PIN changed successfully"));
    }

    @Test
    @DisplayName("Should get transaction history successfully")
    void shouldGetTransactionHistorySuccessfully() throws Exception {
        Transaction transaction1 = new Transaction();
        transaction1.setId(1L);
        transaction1.setAccountNumber("1234567890");
        transaction1.setType(Transaction.TransactionType.DEPOSIT);
        transaction1.setAmount(new BigDecimal("1000.00"));
        transaction1.setBalanceAfter(new BigDecimal("1000.00"));
        transaction1.setTimestamp(LocalDateTime.now());
        transaction1.setDescription("Initial deposit");

        Transaction transaction2 = new Transaction();
        transaction2.setId(2L);
        transaction2.setAccountNumber("1234567890");
        transaction2.setType(Transaction.TransactionType.WITHDRAWAL);
        transaction2.setAmount(new BigDecimal("100.00"));
        transaction2.setBalanceAfter(new BigDecimal("900.00"));
        transaction2.setTimestamp(LocalDateTime.now());
        transaction2.setDescription("ATM withdrawal");

        List<Transaction> transactions = Arrays.asList(transaction2, transaction1);

        when(atmService.getTransactionHistory(eq("1234567890"), eq("1234")))
                .thenReturn(transactions);

        mockMvc.perform(get("/api/atm/transactions/1234567890")
                        .param("pin", "1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$[1].type").value("DEPOSIT"));
    }

    @Test
    @DisplayName("Should reject transaction history request without PIN")
    void shouldRejectTransactionHistoryWithoutPin() throws Exception {
        mockMvc.perform(get("/api/atm/transactions/1234567890"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle missing request body")
    void shouldHandleMissingRequestBody() throws Exception {
        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle malformed JSON")
    void shouldHandleMalformedJson() throws Exception {
        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest());
    }
}