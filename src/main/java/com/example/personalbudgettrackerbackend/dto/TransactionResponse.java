package com.example.personalbudgettrackerbackend.dto;



import com.example.personalbudgettrackerbackend.types.RecurringPeriod;
import com.example.personalbudgettrackerbackend.types.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TransactionResponse {
    private Long id;
    private Long accountId;
    private String description;
    private BigDecimal totalAmount;
    private TransactionType type;
    private LocalDateTime date;
    private List<CategorySplitResponse> categorySplits;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private RecurringPeriod recurringPeriod;

    // Add getter/setter
    public RecurringPeriod getRecurringPeriod() {
        return recurringPeriod;
    }

    public void setRecurringPeriod(RecurringPeriod recurringPeriod) {
        this.recurringPeriod = recurringPeriod;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public List<CategorySplitResponse> getCategorySplits() {
        return categorySplits;
    }

    public void setCategorySplits(List<CategorySplitResponse> categorySplits) {
        this.categorySplits = categorySplits;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
