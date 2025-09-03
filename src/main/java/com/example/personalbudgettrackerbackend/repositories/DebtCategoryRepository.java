package com.example.personalbudgettrackerbackend.repositories;



import com.example.personalbudgettrackerbackend.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUserId(Long userId);
//    List<Category> findByAccountId(Long accountId);
//    List<Category> findByUserIdAndAccountId(Long userId, Long accountId);
    Optional<Category> findByIdAndUserId(Long id, Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
    List<Category> findByUserIdAndIsEnabledTrue(Long userId);
}
