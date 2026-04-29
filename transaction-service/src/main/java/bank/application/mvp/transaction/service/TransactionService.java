package bank.application.mvp.transaction.service;

import bank.application.mvp.shared.dto.TransactionEvent;
import bank.application.mvp.transaction.client.AccountServiceClient;
import bank.application.mvp.transaction.dto.*;
import bank.application.mvp.transaction.entity.Transaction;
import bank.application.mvp.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountServiceClient accountServiceClient;
    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    private static final String TRANSACTION_EVENTS_TOPIC = "transaction-events";

    @Transactional
    public TransactionResponse deposit(UUID userId, DepositRequest request) {
        log.info("Processing deposit: userId={}, accountId={}, amount={}", 
                userId, request.getAccountId(), request.getAmount());

        try {
            // Update account balance
            accountServiceClient.updateBalance(request.getAccountId(), request.getAmount());

            // Create transaction record
            Transaction transaction = Transaction.builder()
                    .accountId(request.getAccountId())
                    .type(Transaction.TransactionType.DEPOSIT)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.COMPLETED)
                    .build();

            Transaction savedTransaction = transactionRepository.save(transaction);
            log.info("Deposit completed: transactionId={}", savedTransaction.getId());

            // Publish event to Kafka
            publishTransactionEvent(savedTransaction, userId);

            return mapToResponse(savedTransaction);
        } catch (Exception e) {
            log.error("Deposit failed: {}", e.getMessage(), e);
            
            // Save failed transaction
            Transaction failedTransaction = Transaction.builder()
                    .accountId(request.getAccountId())
                    .type(Transaction.TransactionType.DEPOSIT)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.FAILED)
                    .build();
            transactionRepository.save(failedTransaction);
            
            throw new RuntimeException("Deposit failed: " + e.getMessage());
        }
    }

    @Transactional
    public TransactionResponse withdraw(UUID userId, WithdrawalRequest request) {
        log.info("Processing withdrawal: userId={}, accountId={}, amount={}", 
                userId, request.getAccountId(), request.getAmount());

        try {
            // Update account balance (negative delta)
            accountServiceClient.updateBalance(request.getAccountId(), request.getAmount().negate());

            // Create transaction record
            Transaction transaction = Transaction.builder()
                    .accountId(request.getAccountId())
                    .type(Transaction.TransactionType.WITHDRAWAL)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.COMPLETED)
                    .build();

            Transaction savedTransaction = transactionRepository.save(transaction);
            log.info("Withdrawal completed: transactionId={}", savedTransaction.getId());

            // Publish event to Kafka
            publishTransactionEvent(savedTransaction, userId);

            return mapToResponse(savedTransaction);
        } catch (IllegalStateException e) {
            log.warn("Withdrawal failed - insufficient funds: {}", e.getMessage());
            
            // Save failed transaction
            Transaction failedTransaction = Transaction.builder()
                    .accountId(request.getAccountId())
                    .type(Transaction.TransactionType.WITHDRAWAL)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.FAILED)
                    .build();
            transactionRepository.save(failedTransaction);
            
            throw e;
        } catch (Exception e) {
            log.error("Withdrawal failed: {}", e.getMessage(), e);
            
            // Save failed transaction
            Transaction failedTransaction = Transaction.builder()
                    .accountId(request.getAccountId())
                    .type(Transaction.TransactionType.WITHDRAWAL)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.FAILED)
                    .build();
            transactionRepository.save(failedTransaction);
            
            throw new RuntimeException("Withdrawal failed: " + e.getMessage());
        }
    }

    @Transactional
    public TransferResponse transfer(UUID userId, TransferRequest request) {
        log.info("Processing transfer: userId={}, source={}, destination={}, amount={}", 
                userId, request.getSourceAccountId(), request.getDestinationAccountId(), request.getAmount());

        // Validate source and destination are different
        if (request.getSourceAccountId().equals(request.getDestinationAccountId())) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }

        UUID transferGroupId = UUID.randomUUID();

        try {
            // Debit source account
            accountServiceClient.updateBalance(request.getSourceAccountId(), request.getAmount().negate());

            // Credit destination account
            accountServiceClient.updateBalance(request.getDestinationAccountId(), request.getAmount());

            // Create source transaction
            Transaction sourceTransaction = Transaction.builder()
                    .accountId(request.getSourceAccountId())
                    .type(Transaction.TransactionType.TRANSFER)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.COMPLETED)
                    .transferGroupId(transferGroupId)
                    .build();

            // Create destination transaction
            Transaction destinationTransaction = Transaction.builder()
                    .accountId(request.getDestinationAccountId())
                    .type(Transaction.TransactionType.TRANSFER)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.COMPLETED)
                    .transferGroupId(transferGroupId)
                    .build();

            Transaction savedSourceTx = transactionRepository.save(sourceTransaction);
            Transaction savedDestinationTx = transactionRepository.save(destinationTransaction);

            log.info("Transfer completed: transferGroupId={}", transferGroupId);

            // Publish events to Kafka
            publishTransactionEvent(savedSourceTx, userId);
            publishTransactionEvent(savedDestinationTx, userId);

            return TransferResponse.builder()
                    .transferGroupId(transferGroupId)
                    .sourceTransaction(mapToResponse(savedSourceTx))
                    .destinationTransaction(mapToResponse(savedDestinationTx))
                    .timestamp(LocalDateTime.now())
                    .build();
        } catch (Exception e) {
            log.error("Transfer failed: {}", e.getMessage(), e);
            
            // Save failed transactions
            Transaction failedSourceTx = Transaction.builder()
                    .accountId(request.getSourceAccountId())
                    .type(Transaction.TransactionType.TRANSFER)
                    .amount(request.getAmount())
                    .status(Transaction.TransactionStatus.FAILED)
                    .transferGroupId(transferGroupId)
                    .build();
            transactionRepository.save(failedSourceTx);
            
            throw new RuntimeException("Transfer failed: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(UUID accountId, int page, int size) {
        log.info("Fetching transaction history: accountId={}, page={}, size={}", accountId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Transaction> transactions = transactionRepository.findByAccountIdOrderByTimestampDesc(accountId, pageable);

        return transactions.map(this::mapToResponse);
    }

    private void publishTransactionEvent(Transaction transaction, UUID userId) {
        TransactionEvent event = TransactionEvent.builder()
                .transactionId(transaction.getId())
                .accountId(transaction.getAccountId())
                .type(transaction.getType().name())
                .amount(transaction.getAmount())
                .userId(userId)
                .timestamp(transaction.getTimestamp())
                .build();

        kafkaTemplate.send(TRANSACTION_EVENTS_TOPIC, transaction.getAccountId().toString(), event)
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        log.info("Transaction event published: transactionId={}", transaction.getId());
                    } else {
                        log.error("Failed to publish transaction event: transactionId={}", transaction.getId(), ex);
                    }
                });
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .transactionId(transaction.getId())
                .accountId(transaction.getAccountId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .transferGroupId(transaction.getTransferGroupId())
                .timestamp(transaction.getTimestamp())
                .build();
    }
}
