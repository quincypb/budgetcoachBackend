package com.example.personalbudgettrackerbackend.service;



import com.example.personalbudgettrackerbackend.dto.CategoryResponse;
import com.example.personalbudgettrackerbackend.dto.CreateCategoryRequest;
import com.example.personalbudgettrackerbackend.dto.UpdateCategoryRequest;
import com.example.personalbudgettrackerbackend.exception.ResourceNotFoundException;
import com.example.personalbudgettrackerbackend.models.Category;
import com.example.personalbudgettrackerbackend.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    private CategoryResponse toResponse(Category category) {
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
//        response.setAccountId(category.getAccountId());
        response.setName(category.getName());
        response.setType(category.getType());
        response.setBudgetAmount(category.getBudgetAmount());
        response.setEnabled(category.isEnabled());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());
        response.setBudgetPeriod(category.getBudgetPeriod());

        return response;
    }

    public List<CategoryResponse> getUserCategories(Long userId) {
        return categoryRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

//    public List<CategoryResponse> getAccountCategories(Long userId, Long accountId) {
//        return categoryRepository.findByUserIdAndAccountId(userId, accountId)
//                .stream()
//                .map(this::toResponse)
//                .collect(Collectors.toList());
//    }

    @Transactional
    public CategoryResponse createCategory(Long userId, CreateCategoryRequest request) {
        Category category = new Category();
        category.setUserId(userId);
//        category.setAccountId(request.getAccountId());
        category.setName(request.getName());
        category.setType(request.getType());
        category.setBudgetAmount(request.getBudgetAmount());
        category.setEnabled(request.isEnabled());

        Category savedCategory = categoryRepository.save(category);
        return toResponse(savedCategory);
    }

    public CategoryResponse getCategory(Long userId, Long categoryId) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse updateCategory(Long userId, Long categoryId, UpdateCategoryRequest request) {
        Category category = categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        category.setName(request.getName());
        category.setType(request.getType());
        category.setBudgetAmount(request.getBudgetAmount());
        category.setEnabled(request.isEnabled());
        category.setBudgetPeriod(request.getBudgetPeriod());  // Add this line


        Category updatedCategory = categoryRepository.save(category);
        return toResponse(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        if (!categoryRepository.existsByIdAndUserId(categoryId, userId)) {
            throw new ResourceNotFoundException("Category not found");
        }
        categoryRepository.deleteById(categoryId);
    }

    public List<CategoryResponse> getEnabledCategories(Long userId) {
        return categoryRepository.findByUserIdAndIsEnabledTrue(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
