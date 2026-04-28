package com.atm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for balance inquiry request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BalanceInquiryRequest {

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotBlank(message = "PIN is required")
    private String pin;
}