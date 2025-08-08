package com.example.personalbudgettrackerbackend.controllers;



import com.example.personalbudgettrackerbackend.dto.CreateTransactionRequest;
import com.example.personalbudgettrackerbackend.dto.TransactionResponse;
import com.example.personalbudgettrackerbackend.dto.UpdateTransactionRequest;
import com.example.personalbudgettrackerbackend.models.UserModel;
import com.example.personalbudgettrackerbackend.service.TransactionService;
import com.example.personalbudgettrackerbackend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;
    private final UserService userService;

    public TransactionController(TransactionService transactionService, UserService userService) {
        this.transactionService = transactionService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @RequestBody CreateTransactionRequest request) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        TransactionResponse response = transactionService.createTransaction(userId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> updateTransaction(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable("id") Long transactionId,
            @RequestBody UpdateTransactionRequest request) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        TransactionResponse response = transactionService.updateTransaction(userId, transactionId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable("id") Long transactionId) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        transactionService.deleteTransaction(userId, transactionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable("id") Long transactionId) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }
        TransactionResponse response = transactionService.getTransaction(userId, transactionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @RequestParam(required = false) List<Long> accountIds,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @RequestParam(defaultValue = "false") Boolean paginate) {
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }



        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        System.out.println("sort: " + sortDirection);
        int pageSize = paginate ? size : Integer.MAX_VALUE;
        PageRequest pageRequest = PageRequest.of(page, pageSize, sort);



        Page<TransactionResponse> transactions = transactionService.getTransactions(
                userId, accountIds, categoryId, startDate, endDate, pageRequest);



        return ResponseEntity.ok(transactions);
    }
}
