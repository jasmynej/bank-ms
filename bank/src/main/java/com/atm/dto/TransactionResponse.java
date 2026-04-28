package com.atm.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for transaction response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private String message;
    private BigDecimal balanceAfter;
    private String transactionType;
    private BigDecimal amount;
}