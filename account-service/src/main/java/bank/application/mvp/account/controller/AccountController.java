package bank.application.mvp.account.controller;

import bank.application.mvp.account.dto.AccountResponse;
import bank.application.mvp.account.dto.BalanceUpdateResponse;
import bank.application.mvp.account.dto.CreateAccountRequest;
import bank.application.mvp.account.service.AccountService;
import bank.application.mvp.shared.dto.AccountBalanceUpdateRequest;
import bank.application.mvp.shared.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;

    @Value("${application.internal-api-key}")
    private String internalApiKey;

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponse>> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            HttpServletRequest httpRequest) {
        
        UUID userId = extractUserId(httpRequest);
        log.info("POST /api/accounts - User: {}, Type: {}", userId, request.getAccountType());
        
        AccountResponse response = accountService.createAccount(userId, request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.<AccountResponse>builder()
                        .success(true)
                        .message("Account created successfully")
                        .data(response)
                        .build());
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccount(
            @PathVariable UUID accountId,
            HttpServletRequest httpRequest) {
        
        UUID userId = extractUserId(httpRequest);
        log.info("GET /api/accounts/{} - User: {}", accountId, userId);
        
        AccountResponse response = accountService.getAccount(accountId, userId);
        
        return ResponseEntity
                .ok(ApiResponse.<AccountResponse>builder()
                        .success(true)
                        .message("Account retrieved successfully")
                        .data(response)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getUserAccounts(HttpServletRequest httpRequest) {
        UUID userId = extractUserId(httpRequest);
        log.info("GET /api/accounts - User: {}", userId);
        
        List<AccountResponse> response = accountService.getUserAccounts(userId);
        
        return ResponseEntity
                .ok(ApiResponse.<List<AccountResponse>>builder()
                        .success(true)
                        .message("Accounts retrieved successfully")
                        .data(response)
                        .build());
    }

    @PatchMapping("/{accountId}/balance")
    public ResponseEntity<ApiResponse<BalanceUpdateResponse>> updateBalance(
            @PathVariable UUID accountId,
            @Valid @RequestBody AccountBalanceUpdateRequest request,
            @RequestHeader(value = "X-Internal-API-Key", required = false) String apiKey) {
        
        log.info("PATCH /api/accounts/{}/balance - Delta: {}", accountId, request.getDelta());
        
        // Validate internal API key
        if (apiKey == null || !apiKey.equals(internalApiKey)) {
            log.warn("Unauthorized internal API call - invalid API key");
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.<BalanceUpdateResponse>builder()
                            .success(false)
                            .message("Unauthorized")
                            .build());
        }
        
        BalanceUpdateResponse response = accountService.updateBalance(accountId, request);
        
        return ResponseEntity
                .ok(ApiResponse.<BalanceUpdateResponse>builder()
                        .success(true)
                        .message("Balance updated successfully")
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
