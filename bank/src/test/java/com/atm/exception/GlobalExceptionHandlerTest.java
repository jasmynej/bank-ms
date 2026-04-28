package com.atm.exception;

import com.atm.controller.AtmController;
import com.atm.dto.WithdrawalRequest;
import com.atm.service.AtmService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for GlobalExceptionHandler
 * Validates error handling and HTTP status codes
 */
@WebMvcTest(AtmController.class)
@DisplayName("Global Exception Handler Tests")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AtmService atmService;

    @Test
    @DisplayName("Should handle AtmException with BAD_REQUEST status")
    void shouldHandleAtmExceptionWithBadRequestStatus() throws Exception {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(atmService.withdraw(any(WithdrawalRequest.class)))
                .thenThrow(new AtmException("Insufficient funds"));

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Insufficient funds"));
    }

    @Test
    @DisplayName("Should handle validation errors")
    void shouldHandleValidationErrors() throws Exception {
        WithdrawalRequest invalidRequest = new WithdrawalRequest();
        // Missing required fields

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle invalid PIN error")
    void shouldHandleInvalidPinError() throws Exception {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("9999");
        request.setAmount(new BigDecimal("100.00"));

        when(atmService.withdraw(any(WithdrawalRequest.class)))
                .thenThrow(new AtmException("Invalid PIN"));

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid PIN"));
    }

    @Test
    @DisplayName("Should handle account not found error")
    void shouldHandleAccountNotFoundError() throws Exception {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("9999999999");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(atmService.withdraw(any(WithdrawalRequest.class)))
                .thenThrow(new AtmException("Account not found"));

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Account not found"));
    }

    @Test
    @DisplayName("Should handle inactive account error")
    void shouldHandleInactiveAccountError() throws Exception {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(atmService.withdraw(any(WithdrawalRequest.class)))
                .thenThrow(new AtmException("Account is inactive"));

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Account is inactive"));
    }

    @Test
    @DisplayName("Should handle generic exceptions with INTERNAL_SERVER_ERROR")
    void shouldHandleGenericExceptionsWithInternalServerError() throws Exception {
        WithdrawalRequest request = new WithdrawalRequest();
        request.setAccountNumber("1234567890");
        request.setPin("1234");
        request.setAmount(new BigDecimal("100.00"));

        when(atmService.withdraw(any(WithdrawalRequest.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(post("/api/atm/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }
}