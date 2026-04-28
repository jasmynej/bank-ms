package com.atm.repository;

import com.atm.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Transaction entity
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Find all transactions for a specific account number
     * @param accountNumber the account number
     * @return list of transactions
     */
    List<Transaction> findByAccountNumberOrderByTimestampDesc(String accountNumber);
}