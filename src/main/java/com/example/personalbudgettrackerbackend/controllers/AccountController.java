package com.example.personalbudgettrackerbackend.controllers;



import com.example.personalbudgettrackerbackend.dto.AccountResponse;
import com.example.personalbudgettrackerbackend.dto.CreateAccountRequest;
import com.example.personalbudgettrackerbackend.dto.UpdateAccountRequest;
import com.example.personalbudgettrackerbackend.models.UserModel;
import com.example.personalbudgettrackerbackend.service.AccountService;
import com.example.personalbudgettrackerbackend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final UserService userService; // Add this


    @Autowired
    public AccountController(AccountService accountService, UserService userService) {
        this.accountService = accountService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getUserAccounts(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId) {


        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }




        List<AccountResponse> accounts = accountService.getUserAccounts(userId);
        return ResponseEntity.ok(accounts);
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @RequestBody CreateAccountRequest request) {

        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }

        AccountResponse created = accountService.createAccount(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long id) {


        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }


        AccountResponse account = accountService.getAccount(userId, id);
        return ResponseEntity.ok(account);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> updateAccount(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long id,
            @RequestBody UpdateAccountRequest request) {


        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }

        AccountResponse updated = accountService.updateAccount(userId, id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(
            @RequestHeader("Authorization") String authHeader,
            @RequestHeader("X-User-ID") Long userId,
            @PathVariable Long id) {

        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty() || !userService.validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).build();
        }

        accountService.deleteAccount(userId, id);
        return ResponseEntity.noContent().build();
    }
}
