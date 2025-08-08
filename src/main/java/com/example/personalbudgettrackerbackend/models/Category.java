package com.example.personalbudgettrackerbackend.models;

import com.example.personalbudgettrackerbackend.types.BudgetPeriod;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long accountId;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryType type;

    @Column(precision = 10, scale = 2)
    private BigDecimal budgetAmount;

    @Column(nullable = false)
    private boolean isEnabled = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BudgetPeriod budgetPeriod = BudgetPeriod.MONTHLY;  // Default value

    // Add getter and setter
    public BudgetPeriod getBudgetPeriod() {
        return budgetPeriod;
    }

    // one category can have many splits
    // mapped by means that the CategorySplit entity has a field named category
    // and the foreign key is in the CategorySplit table
    // orphanremoval = true means that if a CategorySplit is removed from the list, it will be deleted from the database
    // Automatically deletes orphaned entities when they are removed from the collection in the parent entity.
    @OneToMany(mappedBy = "category", orphanRemoval = true)
    private List<CategorySplit> categorySplits = new ArrayList<>();

    public void setBudgetPeriod(BudgetPeriod budgetPeriod) {
        this.budgetPeriod = budgetPeriod;
    }

    public enum CategoryType {
        EXPENSE,
        INCOME
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CategoryType getType() {
        return type;
    }

    public void setType(CategoryType type) {
        this.type = type;
    }

    public BigDecimal getBudgetAmount() {
        return budgetAmount;
    }

    public void setBudgetAmount(BigDecimal budgetAmount) {
        this.budgetAmount = budgetAmount;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean isEnabled) {
        this.isEnabled = isEnabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
