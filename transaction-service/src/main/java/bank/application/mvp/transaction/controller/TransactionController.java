package bank.application.mvp.transaction.controller;

import bank.application.mvp.shared.dto.ApiResponse;
import bank.application.mvp.transaction.dto.*;
import bank.application.mvp.transaction.service.TransactionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            @Valid @RequestBody DepositRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = extractUserId(httpRequest);
        log.info("POST /api/transactions/deposit - User: {}, Account: {}, Amount: {}", 
                userId, request.getAccountId(), request.getAmount());
        
        TransactionResponse response = transactionService.deposit(userId, request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.<TransactionResponse>builder()
                        .success(true)
                        .message("Deposit successful")
                        .data(response)
                        .build());
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            @Valid @RequestBody WithdrawalRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = extractUserId(httpRequest);
        log.info("POST /api/transactions/withdraw - User: {}, Account: {}, Amount: {}", 
                userId, request.getAccountId(), request.getAmount());
        
        TransactionResponse response = transactionService.withdraw(userId, request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.<TransactionResponse>builder()
                        .success(true)
                        .message("Withdrawal successful")
                        .data(response)
                        .build());
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransferResponse>> transfer(
            @Valid @RequestBody TransferRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = extractUserId(httpRequest);
        log.info("POST /api/transactions/transfer - User: {}, Source: {}, Destination: {}, Amount: {}", 
                userId, request.getSourceAccountId(), request.getDestinationAccountId(), request.getAmount());
        
        TransferResponse response = transactionService.transfer(userId, request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.<TransferResponse>builder()
                        .success(true)
                        .message("Transfer successful")
                        .data(response)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactionHistory(
            @RequestParam UUID accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest httpRequest) {
        
        UUID userId = extractUserId(httpRequest);
        log.info("GET /api/transactions - User: {}, Account: {}, Page: {}, Size: {}", 
                userId, accountId, page, size);
        
        Page<TransactionResponse> response = transactionService.getTransactionHistory(accountId, page, size);
        
        return ResponseEntity
                .ok(ApiResponse.<Page<TransactionResponse>>builder()
                        .success(true)
                        .message("Transaction history retrieved successfully")
                        .data(response)
                        .build());
    }

    private UUID extractUserId(HttpServletRequest request) {
        UUID userId = (UUID) request.getAttribute("userId");
        if (userId == null) {
            log.error("User ID not found in request - JWT validation may have failed");
            throw new IllegalStateException("Unauthorized - valid JWT required");
        }
        return userId;
    }
}
