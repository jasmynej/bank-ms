package bank.application.mvp.transaction.client;

import bank.application.mvp.shared.dto.AccountBalanceUpdateRequest;
import bank.application.mvp.shared.dto.ApiResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountServiceClient {

    private final RestTemplate restTemplate;

    @Value("${application.account-service.url}")
    private String accountServiceUrl;

    @Value("${application.internal-api-key}")
    private String internalApiKey;

    @CircuitBreaker(name = "accountService", fallbackMethod = "updateBalanceFallback")
    public void updateBalance(UUID accountId, BigDecimal delta) {
        log.info("Calling Account Service to update balance: accountId={}, delta={}", accountId, delta);

        String url = accountServiceUrl + "/api/accounts/" + accountId + "/balance";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Internal-API-Key", internalApiKey);

        AccountBalanceUpdateRequest request = AccountBalanceUpdateRequest.builder()
                .delta(delta)
                .build();

        HttpEntity<AccountBalanceUpdateRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<ApiResponse<Object>> response = restTemplate.exchange(
                url,
                HttpMethod.PATCH,
                entity,
                new ParameterizedTypeReference<ApiResponse<Object>>() {}
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            log.info("Balance updated successfully for account: {}", accountId);
        } else if (response.getStatusCode() == HttpStatus.UNPROCESSABLE_ENTITY) {
            log.warn("Insufficient funds for account: {}", accountId);
            throw new IllegalStateException("Insufficient funds");
        } else {
            log.error("Failed to update balance: {}", response.getStatusCode());
            throw new RuntimeException("Failed to update account balance");
        }
    }

    @SuppressWarnings("unused")
    private void updateBalanceFallback(UUID accountId, BigDecimal delta, Exception ex) {
        log.error("Circuit breaker fallback triggered for account: {}, error: {}", accountId, ex.getMessage());
        throw new RuntimeException("Account service is currently unavailable. Please try again later.");
    }
}
