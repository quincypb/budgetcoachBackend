package com.example.personalbudgettrackerbackend.dto;


import java.math.BigDecimal;

public class CategorySplitRequest {
    private Long categoryId;
    private BigDecimal amount;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}

