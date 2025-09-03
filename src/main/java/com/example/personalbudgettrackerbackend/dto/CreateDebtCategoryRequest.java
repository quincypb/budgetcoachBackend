package com.example.personalbudgettrackerbackend.dto;



import com.example.personalbudgettrackerbackend.models.Category.CategoryType;
import com.example.personalbudgettrackerbackend.types.BudgetPeriod;

import java.math.BigDecimal;

public class CreateCategoryRequest {
//    private Long accountId;
    private String name;
    private CategoryType type;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    private Long categoryId;

    private BigDecimal budgetAmount;
    private boolean isEnabled = true;
    // ... existing fields ...
    private BudgetPeriod budgetPeriod = BudgetPeriod.MONTHLY;

    public BudgetPeriod getBudgetPeriod() {
        return budgetPeriod;
    }

    public void setBudgetPeriod(BudgetPeriod budgetPeriod) {
        this.budgetPeriod = budgetPeriod;
    }

    // Getters and Setters
//    public Long getAccountId() {
//        return accountId;
//    }
//
//    public void setAccountId(Long accountId) {
//        this.accountId = accountId;
//    }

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
}
