package bank.application.mvp.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO representing the TransactionCompleted event published to Kafka.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEvent {
    private UUID transactionId;
    private UUID accountId;
    private String type; // DEPOSIT | WITHDRAWAL | TRANSFER
    private BigDecimal amount;
    private UUID userId;
    private Instant timestamp;
    private String correlationId;
}
