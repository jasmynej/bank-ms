package bank.application.mvp.notification.consumer;

import bank.application.mvp.notification.entity.Notification;
import bank.application.mvp.notification.repository.NotificationRepository;
import bank.application.mvp.shared.dto.TransactionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventConsumer {

    private final NotificationRepository notificationRepository;

    @KafkaListener(
            topics = "transaction-events",
            groupId = "notification-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeTransactionEvent(TransactionEvent event) {
        log.info("Received transaction event: transactionId={}, accountId={}, type={}, amount={}",
                event.getTransactionId(), event.getAccountId(), event.getType(), event.getAmount());

        try {
            // Generate notification message
            String message = generateNotificationMessage(event);

            // Create notification entity
            Notification notification = Notification.builder()
                    .userId(event.getUserId())
                    .accountId(event.getAccountId())
                    .transactionId(event.getTransactionId())
                    .message(message)
                    .notificationType(Notification.NotificationType.TRANSACTION_ALERT)
                    .build();

            // Save notification to database
            notificationRepository.save(notification);

            // Log notification (MVP: console output)
            log.info("NOTIFICATION SENT - User: {}, Message: {}", event.getUserId(), message);

        } catch (Exception e) {
            log.error("Failed to process transaction event: transactionId={}", event.getTransactionId(), e);
        }
    }

    private String generateNotificationMessage(TransactionEvent event) {
        return switch (event.getType()) {
            case "DEPOSIT" -> String.format(
                    "Deposit of $%.2f has been credited to your account ending in %s.",
                    event.getAmount(),
                    getAccountSuffix(event.getAccountId())
            );
            case "WITHDRAWAL" -> String.format(
                    "Withdrawal of $%.2f has been debited from your account ending in %s.",
                    event.getAmount(),
                    getAccountSuffix(event.getAccountId())
            );
            case "TRANSFER" -> String.format(
                    "Transfer of $%.2f has been processed for your account ending in %s.",
                    event.getAmount(),
                    getAccountSuffix(event.getAccountId())
            );
            default -> String.format(
                    "Transaction of $%.2f has been processed for your account.",
                    event.getAmount()
            );
        };
    }

    private String getAccountSuffix(java.util.UUID accountId) {
        // Get last 4 characters of account ID for display
        String accountIdStr = accountId.toString().replace("-", "");
        return accountIdStr.substring(Math.max(0, accountIdStr.length() - 4));
    }
}
