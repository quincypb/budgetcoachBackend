package com.example.personalbudgettrackerbackend.controllers;

import com.example.personalbudgettrackerbackend.dto.LoginRequest;
import com.example.personalbudgettrackerbackend.dto.LoginResponse;
import com.example.personalbudgettrackerbackend.dto.SignupRequest;
import com.example.personalbudgettrackerbackend.dto.SignupResponse;
import com.example.personalbudgettrackerbackend.models.UserModel;
import com.example.personalbudgettrackerbackend.repositories.UserRepository;
import com.example.personalbudgettrackerbackend.service.UserService;


import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

import com.example.personalbudgettrackerbackend.utils.SimplePasswordEncoder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }




    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(@RequestBody SignupRequest req) {
        SignupResponse res = userService.signup(req);
        if (!res.isSuccess()) {
            return ResponseEntity.badRequest().body(res);
        }
        return ResponseEntity.ok(res);
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
        LoginResponse res = userService.login(req);
        if (!res.isSuccess()) {
            return ResponseEntity.badRequest().body(res);
        }
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoginResponse> getUserById(@PathVariable Long id, @RequestHeader("Authorization") String authorizationHeader) {
        // Extract token from the Authorization header
        String token = authorizationHeader.replace("Bearer ", "");

        // Fetch user details
        Optional<UserModel> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).build(); // Return 404 if user not found
        }

        UserModel user = userOpt.get();

        // Validate the token using the user
        if (!userService.validateToken(token, user)) {
            return ResponseEntity.status(401).build(); // Return 401 if token is invalid
        }

        // Transform the user data into a LoginResponse
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setSuccess(true);
        loginResponse.setMessage("User retrieved successfully.");
        loginResponse.setId(user.getId());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setFirstName(user.getFirstName());
        loginResponse.setLastName(user.getLastName());
        loginResponse.setPhoneNumber(user.getPhoneNumber());


        return ResponseEntity.ok(loginResponse);
    }






    @PostMapping("/update")
    public ResponseEntity<?> updateUser(
            @RequestHeader("X-User-ID") String userId,
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> updateRequest) {

        // Delegate the logic to the service layer
        return userService.updateUser(userId, authHeader, updateRequest);
    }





}