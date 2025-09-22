package com.Banking.project.service;



import com.Banking.project.model.Account;
import com.Banking.project.model.Transaction;
import com.Banking.project.repository.AccountRepository;
import com.Banking.project.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    public Optional<Account> getById(Long id) {
        return accountRepository.findById(id);
    }

    public Account create(Account account) {
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        return accountRepository.save(account);
    }

    @Transactional
    public String transfer(Long fromId, Long toId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Amount must be greater than zero.";
        }
        Optional<Account> fromOpt = accountRepository.findById(fromId);
        Optional<Account> toOpt = accountRepository.findById(toId);

        if (fromOpt.isEmpty() || toOpt.isEmpty()) {
            return "Account not found.";
        }

        Account fromAcc = fromOpt.get();
        Account toAcc = toOpt.get();

        if (fromAcc.getBalance().compareTo(amount) < 0) {
            return "Insufficient funds.";
        }

        fromAcc.setBalance(fromAcc.getBalance().subtract(amount));
        toAcc.setBalance(toAcc.getBalance().add(amount));

        accountRepository.save(fromAcc);
        accountRepository.save(toAcc);

        Transaction transaction = new Transaction(fromId, toId, amount);
        transactionRepository.save(transaction);

        return "Transfer successful.";
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
