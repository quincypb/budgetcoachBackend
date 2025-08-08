package com.example.personalbudgettrackerbackend.service;



import com.example.personalbudgettrackerbackend.dto.AccountResponse;
import com.example.personalbudgettrackerbackend.dto.CreateAccountRequest;
import com.example.personalbudgettrackerbackend.dto.UpdateAccountRequest;
import com.example.personalbudgettrackerbackend.exception.ResourceNotFoundException;
import com.example.personalbudgettrackerbackend.models.Account;
import com.example.personalbudgettrackerbackend.repositories.AccountRepository;
import com.example.personalbudgettrackerbackend.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository; // Assuming you have a TransactionRepository


    @Autowired
    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    private AccountResponse toResponse(Account account) {
        AccountResponse response = new AccountResponse();
        response.setId(account.getId());
        response.setName(account.getName());
        response.setType(account.getType());
        response.setBalance(account.getBalance());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());
        return response;
    }

    public List<AccountResponse> getUserAccounts(Long userId) {
        return accountRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AccountResponse createAccount(Long userId, CreateAccountRequest request) {
        Account account = new Account();
        account.setUserId(userId);
        account.setName(request.getName());
        account.setType(request.getType());
        account.setBalance(request.getBalance() != null ?
                request.getBalance() : BigDecimal.ZERO);

        Account savedAccount = accountRepository.save(account);
        return toResponse(savedAccount);
    }

    public AccountResponse getAccount(Long userId, Long accountId) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return toResponse(account);
    }

    @Transactional
    public AccountResponse updateAccount(Long userId, Long accountId, UpdateAccountRequest request) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        account.setName(request.getName());
        account.setType(request.getType());
        account.setBalance(request.getBalance() != null ?
                request.getBalance() : BigDecimal.ZERO);

        Account updatedAccount = accountRepository.save(account);
        return toResponse(updatedAccount);
    }

    @Transactional
    public void deleteAccount(Long userId, Long accountId) {
        if (!accountRepository.existsByIdAndUserId(accountId, userId)) {
            throw new ResourceNotFoundException("Account not found");
        }

//        // First check if there are any transactions
//        boolean hasTransactions = transactionRepository.existsByAccountId(accountId);
//        if (hasTransactions) {
//            throw new IllegalStateException("Cannot delete account with existing transactions");
//        }

        accountRepository.deleteById(accountId);
    }
}
