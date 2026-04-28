package com.atm.service;

import com.atm.dto.*;
import com.atm.exception.AtmException;
import com.atm.model.Account;
import com.atm.model.Transaction;
import com.atm.repository.AccountRepository;
import com.atm.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

/**
 * Service class for ATM operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AtmService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Random random = new Random();

    /**
     * Create a new account
     */
    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        log.info("Creating new account for: {}", request.getAccountHolderName());

        // Generate unique account number
        String accountNumber = generateAccountNumber();

        // Create account
        Account account = new Account();
        account.setAccountNumber(accountNumber);
        account.setAccountHolderName(request.getAccountHolderName());
        account.setPin(request.getPin()); // In production, this should be hashed
        account.setBalance(request.getInitialDeposit());
        account.setActive(true);

        account = accountRepository.save(account);

        // Record initial deposit transaction
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(accountNumber);
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(request.getInitialDeposit());
        transaction.setBalanceAfter(request.getInitialDeposit());
        transaction.setDescription("Initial deposit");
        transactionRepository.save(transaction);

        log.info("Account created successfully: {}", accountNumber);
        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountHolderName(),
                account.getBalance(),
                "Account created successfully"
        );
    }

    /**
     * Withdraw money from account
     */
    @Transactional
    public TransactionResponse withdraw(WithdrawalRequest request) {
        log.info("Processing withdrawal for account: {}", request.getAccountNumber());

        Account account = validateAccountAndPin(request.getAccountNumber(), request.getPin());

        // Check sufficient balance
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new AtmException("Insufficient funds");
        }

        // Update balance
        BigDecimal newBalance = account.getBalance().subtract(request.getAmount());
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(request.getAccountNumber());
        transaction.setType(Transaction.TransactionType.WITHDRAWAL);
        transaction.setAmount(request.getAmount());
        transaction.setBalanceAfter(newBalance);
        transaction.setDescription("ATM withdrawal");
        transactionRepository.save(transaction);

        log.info("Withdrawal successful for account: {}", request.getAccountNumber());
        return new TransactionResponse(
                "Withdrawal successful",
                newBalance,
                "WITHDRAWAL",
                request.getAmount()
        );
    }

    /**
     * Deposit money to account
     */
    @Transactional
    public TransactionResponse deposit(DepositRequest request) {
        log.info("Processing deposit for account: {}", request.getAccountNumber());

        Account account = validateAccountAndPin(request.getAccountNumber(), request.getPin());

        // Update balance
        BigDecimal newBalance = account.getBalance().add(request.getAmount());
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(request.getAccountNumber());
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(request.getAmount());
        transaction.setBalanceAfter(newBalance);
        transaction.setDescription("ATM deposit");
        transactionRepository.save(transaction);

        log.info("Deposit successful for account: {}", request.getAccountNumber());
        return new TransactionResponse(
                "Deposit successful",
                newBalance,
                "DEPOSIT",
                request.getAmount()
        );
    }

    /**
     * Check account balance
     */
    @Transactional(readOnly = true)
    public TransactionResponse checkBalance(BalanceInquiryRequest request) {
        log.info("Checking balance for account: {}", request.getAccountNumber());

        Account account = validateAccountAndPin(request.getAccountNumber(), request.getPin());

        // Record balance inquiry
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(request.getAccountNumber());
        transaction.setType(Transaction.TransactionType.BALANCE_INQUIRY);
        transaction.setAmount(BigDecimal.ZERO);
        transaction.setBalanceAfter(account.getBalance());
        transaction.setDescription("Balance inquiry");
        transactionRepository.save(transaction);

        return new TransactionResponse(
                "Balance inquiry successful",
                account.getBalance(),
                "BALANCE_INQUIRY",
                BigDecimal.ZERO
        );
    }

    /**
     * Change account PIN
     */
    @Transactional
    public TransactionResponse changePin(PinChangeRequest request) {
        log.info("Processing PIN change for account: {}", request.getAccountNumber());

        Account account = validateAccountAndPin(request.getAccountNumber(), request.getCurrentPin());

        // Update PIN
        account.setPin(request.getNewPin()); // In production, this should be hashed
        accountRepository.save(account);

        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setAccountNumber(request.getAccountNumber());
        transaction.setType(Transaction.TransactionType.PIN_CHANGE);
        transaction.setAmount(BigDecimal.ZERO);
        transaction.setBalanceAfter(account.getBalance());
        transaction.setDescription("PIN changed");
        transactionRepository.save(transaction);

        log.info("PIN changed successfully for account: {}", request.getAccountNumber());
        return new TransactionResponse(
                "PIN changed successfully",
                account.getBalance(),
                "PIN_CHANGE",
                BigDecimal.ZERO
        );
    }

    /**
     * Get transaction history for an account
     */
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionHistory(String accountNumber, String pin) {
        log.info("Fetching transaction history for account: {}", accountNumber);
        validateAccountAndPin(accountNumber, pin);
        return transactionRepository.findByAccountNumberOrderByTimestampDesc(accountNumber);
    }

    /**
     * Validate account and PIN
     */
    private Account validateAccountAndPin(String accountNumber, String pin) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AtmException("Account not found"));

        if (!account.getActive()) {
            throw new AtmException("Account is inactive");
        }

        if (!account.getPin().equals(pin)) {
            throw new AtmException("Invalid PIN");
        }

        return account;
    }

    /**
     * Generate unique account number
     */
    private String generateAccountNumber() {
        String accountNumber;
        do {
            // Generate 10-digit account number
            accountNumber = String.format("%010d", random.nextInt(1000000000));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}