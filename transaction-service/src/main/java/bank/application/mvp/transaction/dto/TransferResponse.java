package bank.application.mvp.transaction.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponse {

    private UUID transferGroupId;
    private TransactionResponse sourceTransaction;
    private TransactionResponse destinationTransaction;
    private LocalDateTime timestamp;
}
