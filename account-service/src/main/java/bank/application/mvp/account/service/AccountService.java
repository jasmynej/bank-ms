package bank.application.mvp.account.service;

import bank.application.mvp.account.dto.AccountResponse;
import bank.application.mvp.account.dto.BalanceUpdateResponse;
import bank.application.mvp.account.dto.CreateAccountRequest;
import bank.application.mvp.account.entity.Account;
import bank.application.mvp.account.repository.AccountRepository;
import bank.application.mvp.shared.dto.AccountBalanceUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final Random random = new Random();

    @Transactional
    public AccountResponse createAccount(UUID userId, CreateAccountRequest request) {
        log.info("Creating account for user: {}, type: {}", userId, request.getAccountType());

        // Generate unique account number
        String accountNumber = generateAccountNumber();

        // Create account entity
        Account account = Account.builder()
                .accountNumber(accountNumber)
                .userId(userId)
                .accountType(request.getAccountType())
                .balance(BigDecimal.ZERO)
                .build();

        // Save account
        Account savedAccount = accountRepository.save(account);
        log.info("Account created successfully: {}", savedAccount.getId());

        return mapToResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID accountId, UUID userId) {
        log.info("Fetching account: {} for user: {}", accountId, userId);

        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> {
                    log.warn("Account not found or unauthorized: {} for user: {}", accountId, userId);
                    return new IllegalArgumentException("Account not found or unauthorized");
                });

        return mapToResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getUserAccounts(UUID userId) {
        log.info("Fetching all accounts for user: {}", userId);

        List<Account> accounts = accountRepository.findByUserId(userId);
        
        return accounts.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BalanceUpdateResponse updateBalance(UUID accountId, AccountBalanceUpdateRequest request) {
        log.info("Updating balance for account: {}, delta: {}", accountId, request.getDelta());

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> {
                    log.warn("Account not found: {}", accountId);
                    return new IllegalArgumentException("Account not found");
                });

        // Calculate new balance
        BigDecimal newBalance = account.getBalance().add(request.getDelta());

        // Check for negative balance
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Insufficient funds for account: {}, current: {}, delta: {}", 
                    accountId, account.getBalance(), request.getDelta());
            throw new IllegalStateException("Insufficient funds");
        }

        // Update balance
        account.setBalance(newBalance);
        accountRepository.save(account);
        
        log.info("Balance updated successfully for account: {}, new balance: {}", accountId, newBalance);

        return BalanceUpdateResponse.builder()
                .accountId(accountId)
                .newBalance(newBalance)
                .build();
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            // Generate 16-digit account number
            long number = 1000000000000000L + (long)(random.nextDouble() * 9000000000000000L);
            accountNumber = String.valueOf(number);
        } while (accountRepository.existsByAccountNumber(accountNumber));
        
        return accountNumber;
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .accountId(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
