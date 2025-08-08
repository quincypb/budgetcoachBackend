package com.example.personalbudgettrackerbackend.controllers;

import com.example.personalbudgettrackerbackend.dto.CategoryResponse;
import com.example.personalbudgettrackerbackend.dto.CreateCategoryRequest;
import com.example.personalbudgettrackerbackend.dto.UpdateCategoryRequest;
import com.example.personalbudgettrackerbackend.models.UserModel;
import com.example.personalbudgettrackerbackend.service.CategoryService;
import com.example.personalbudgettrackerbackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService; // Add this

    @Autowired
    public CategoryController(CategoryService categoryService, UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getUserCategories(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @RequestParam(required = false) Long accountId) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        List<CategoryResponse> categories = accountId != null
                ? categoryService.getAccountCategories(userId, accountId)
                : categoryService.getUserCategories(userId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/default")
    public ResponseEntity<List<CategoryResponse>> getDefaultCategories(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        List<CategoryResponse> categories = categoryService.getEnabledCategories(userId);
        return ResponseEntity.ok(categories);
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @RequestBody CreateCategoryRequest request) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        CategoryResponse created = categoryService.createCategory(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategory(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        CategoryResponse category = categoryService.getCategory(userId, id);
        return ResponseEntity.ok(category);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long id,
            @RequestBody UpdateCategoryRequest request) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        CategoryResponse updated = categoryService.updateCategory(userId, id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        categoryService.deleteCategory(userId, id);
        return ResponseEntity.noContent().build();
    }
}
