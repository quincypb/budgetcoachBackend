package com.example.personalbudgettrackerbackend.repositories;



import com.example.personalbudgettrackerbackend.models.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    // Find transaction by ID and user ID for security
    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    // Get all transactions for a user with pagination
    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    // Find transactions by account ID with pagination
    @Query("SELECT t FROM Transaction t JOIN t.categorySplits cs WHERE t.userId = :userId AND cs.category.id = :categoryId")
    Page<Transaction> findByUserIdAndCategoryId(@Param("userId") Long userId, @Param("categoryId") Long categoryId, Pageable pageable);
    // Find transactions by category ID with pagination

    @Query("SELECT t FROM Transaction t WHERE t.userId = :userId AND t.accountId = :accountId")
    Page<Transaction> findByUserIdAndAccountId(
            @Param("userId") Long userId,
            @Param("accountId") Long accountId,
            Pageable pageable);
    // Find transactions within a date range
    Page<Transaction> findByUserIdAndDateBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Find transactions by account for balance calculation
    List<Transaction> findByUserIdAndAccountIdAndDateLessThanEqual(Long userId, Long accountId, LocalDateTime date);

    // Delete all transactions for a user (for account cleanup)
    void deleteByUserIdAndAccountId(Long userId, Long accountId);

    Page<Transaction> findByUserIdAndAccountIdIn(Long userId, List<Long> accountIds, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Transaction t JOIN t.categorySplits cs " +
            "WHERE t.userId = :userId AND t.accountId IN :accountIds " +
            "AND cs.category.id = :categoryId")
    Page<Transaction> findByUserIdAndAccountIdInAndCategoryId(
            @Param("userId") Long userId,
            @Param("accountIds") List<Long> accountIds,
            @Param("categoryId") Long categoryId,
            Pageable pageable);
}
