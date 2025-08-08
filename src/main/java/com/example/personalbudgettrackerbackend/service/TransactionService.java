package com.example.personalbudgettrackerbackend.service;



import com.example.personalbudgettrackerbackend.dto.*;
import com.example.personalbudgettrackerbackend.exception.ResourceNotFoundException;
import com.example.personalbudgettrackerbackend.models.Account;
import com.example.personalbudgettrackerbackend.models.Category;
import com.example.personalbudgettrackerbackend.models.CategorySplit;
import com.example.personalbudgettrackerbackend.models.Transaction;
import com.example.personalbudgettrackerbackend.types.TransactionType;
import com.example.personalbudgettrackerbackend.repositories.AccountRepository;
import com.example.personalbudgettrackerbackend.repositories.CategoryRepository;
import com.example.personalbudgettrackerbackend.repositories.CategorySplitRepository;
import com.example.personalbudgettrackerbackend.repositories.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategorySplitRepository categorySplitRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            CategorySplitRepository categorySplitRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categorySplitRepository = categorySplitRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public TransactionResponse createTransaction(Long userId, CreateTransactionRequest request) {
        // Validate account exists and belongs to user
        Account account = accountRepository.findByIdAndUserId(request.getAccountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Validate all categories exist and belong to user
        validateCategories(userId, request.getCategorySplits());

        // Validate total split amount equals transaction amount
        validateSplitAmounts(request.getTotalAmount(), request.getCategorySplits());

        // Create transaction
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setAccountId(request.getAccountId());
        transaction.setDate(request.getDate());
        transaction.setTotalAmount(request.getTotalAmount());
        transaction.setDescription(request.getDescription());
        transaction.setType(request.getType());
        transaction.setRecurringPeriod(request.getRecurringPeriod());

        transaction = transactionRepository.save(transaction);

        // Create category splits
        List<CategorySplit> splits = createCategorySplits(transaction, request.getCategorySplits());
        transaction.setCategorySplits(splits);

        // Update account balance
        updateAccountBalance(account, request.getTotalAmount(), request.getType());

        return convertToResponse(transaction);
    }

    @Transactional
    public TransactionResponse updateTransaction(Long userId, Long transactionId, UpdateTransactionRequest request) {
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        Account account = accountRepository.findByIdAndUserId(transaction.getAccountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Revert previous account balance
        updateAccountBalance(account, transaction.getTotalAmount().negate(), transaction.getType());

        // Update transaction fields
        transaction.setDate(request.getDate());
        transaction.setTotalAmount(request.getTotalAmount());
        transaction.setDescription(request.getDescription());
        transaction.setType(request.getType());
        transaction.setRecurringPeriod(request.getRecurringPeriod());

        // Validate and update category splits
        validateCategories(userId, request.getCategorySplits());
        validateSplitAmounts(request.getTotalAmount(), request.getCategorySplits());

        // Delete existing splits and create new ones
        categorySplitRepository.deleteByTransactionId(transactionId);
        List<CategorySplit> splits = createCategorySplits(transaction, request.getCategorySplits());
        transaction.setCategorySplits(splits);

        // Update account with new amount
        updateAccountBalance(account, request.getTotalAmount(), request.getType());

        transaction = transactionRepository.save(transaction);
        return convertToResponse(transaction);
    }

    @Transactional
    public void deleteTransaction(Long userId, Long transactionId) {
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

        Account account = accountRepository.findByIdAndUserId(transaction.getAccountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Revert the account balance
        updateAccountBalance(account, transaction.getTotalAmount().negate(), transaction.getType());

        // Delete category splits and transaction
        categorySplitRepository.deleteByTransactionId(transactionId);
        transactionRepository.delete(transaction);
    }

    public TransactionResponse getTransaction(Long userId, Long transactionId) {
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        return convertToResponse(transaction);
    }

    public Page<TransactionResponse> getTransactions(Long userId, List<Long> accountIds, Long categoryId,
                                                     LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Page<Transaction> transactions;


        if (accountIds != null && !accountIds.isEmpty() && categoryId != null) {
            transactions = transactionRepository.findByUserIdAndAccountIdInAndCategoryId(userId, accountIds, categoryId, pageable);
        } else if (accountIds != null && !accountIds.isEmpty()) {
            transactions = transactionRepository.findByUserIdAndAccountIdIn(userId, accountIds, pageable);
        } else if (categoryId != null) {
            transactions = transactionRepository.findByUserIdAndCategoryId(userId, categoryId, pageable);
        } else if (startDate != null && endDate != null) {
            transactions = transactionRepository.findByUserIdAndDateBetween(userId, startDate, endDate, pageable);
        } else {
            transactions = transactionRepository.findByUserId(userId, pageable);
        }

        return transactions.map(this::convertToResponse);
    }

    private void validateCategories(Long userId, List<CategorySplitRequest> splits) {
        splits.forEach(split -> {
            if (!categoryRepository.existsByIdAndUserId(split.getCategoryId(), userId)) {
                throw new ResourceNotFoundException("Category not found: " + split.getCategoryId());
            }
        });
    }

    private void validateSplitAmounts(BigDecimal totalAmount, List<CategorySplitRequest> splits) {
        if (splits == null || splits.isEmpty()) {
            return; // Early return if splits are empty
        }

        BigDecimal splitSum = splits.stream()
                .map(CategorySplitRequest::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (splitSum.compareTo(totalAmount.abs()) != 0) {
            throw new IllegalArgumentException("Sum of category splits must equal transaction amount");
        }
    }

    private List<CategorySplit> createCategorySplits(Transaction transaction, List<CategorySplitRequest> splitRequests) {
        return splitRequests.stream().map(splitRequest -> {
            CategorySplit split = new CategorySplit();
            split.setTransaction(transaction);
            Category category = categoryRepository.findById(splitRequest.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            split.setCategory(category);  // Use this instead of setCategoryId
            split.setAmount(splitRequest.getAmount());
            return categorySplitRepository.save(split);
        }).collect(Collectors.toList());
    }

    private void updateAccountBalance(Account account, BigDecimal amount, TransactionType type) {
        BigDecimal adjustment = type == TransactionType.EXPENSE ? amount.negate() : amount;
        account.setBalance(account.getBalance().add(adjustment));
        accountRepository.save(account);
    }

    private TransactionResponse convertToResponse(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setAccountId(transaction.getAccountId());
        response.setDate(transaction.getDate());
        response.setTotalAmount(transaction.getTotalAmount());
        response.setDescription(transaction.getDescription());
        response.setType(transaction.getType());
        response.setRecurringPeriod(transaction.getRecurringPeriod());


        List<CategorySplitResponse> splitResponses = transaction.getCategorySplits().stream()
                .map(split -> {
                    CategorySplitResponse splitResponse = new CategorySplitResponse();
                    splitResponse.setId(split.getId());
                    splitResponse.setCategoryId(split.getCategory().getId());
                    splitResponse.setAmount(split.getAmount());
                    return splitResponse;
                }).collect(Collectors.toList());

        response.setCategorySplits(splitResponses);
        return response;
    }
}
