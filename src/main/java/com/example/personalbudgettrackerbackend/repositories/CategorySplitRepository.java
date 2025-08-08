package com.example.personalbudgettrackerbackend.repositories;



import com.example.personalbudgettrackerbackend.models.CategorySplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategorySplitRepository extends JpaRepository<CategorySplit, Long> {
    List<CategorySplit> findByTransactionId(Long transactionId);
    void deleteByTransactionId(Long transactionId);
}
