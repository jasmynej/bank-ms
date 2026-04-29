package bank.application.mvp.transaction.dto;

import bank.application.mvp.transaction.entity.Transaction.TransactionStatus;
import bank.application.mvp.transaction.entity.Transaction.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private UUID transactionId;
    private UUID accountId;
    private TransactionType type;
    private BigDecimal amount;
    private TransactionStatus status;
    private UUID transferGroupId;
    private LocalDateTime timestamp;
}
