package bank.application.mvp.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO used by Transaction Service when calling Account Service internal balance update endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountBalanceUpdateRequest {
    private BigDecimal delta; // positive for credit, negative for debit
    private String correlationId;
}
