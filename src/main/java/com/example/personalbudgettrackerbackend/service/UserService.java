package com.example.personalbudgettrackerbackend.service;

import com.example.personalbudgettrackerbackend.dto.LoginRequest;
import com.example.personalbudgettrackerbackend.dto.LoginResponse;
import com.example.personalbudgettrackerbackend.dto.SignupRequest;
import com.example.personalbudgettrackerbackend.dto.SignupResponse;
import com.example.personalbudgettrackerbackend.models.UserModel;
import com.example.personalbudgettrackerbackend.repositories.UserRepository;
import com.example.personalbudgettrackerbackend.utils.SimplePasswordEncoder;
import com.example.personalbudgettrackerbackend.utils.TokenUtil;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;


import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public SignupResponse signup(SignupRequest req) {
        SignupResponse res = new SignupResponse();

        // Custom validation logic
        if (req.getEmail() == null || req.getEmail().isEmpty()) {
            res.setSuccess(false);
            res.setMessage("Email is required.");
            return res;
        } else if (!req.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            res.setSuccess(false);
            res.setMessage("Invalid email.");
            return res;
        }

        if (req.getFirstName() == null || req.getFirstName().isEmpty()) {
            res.setSuccess(false);
            res.setMessage("First name is required.");
            return res;
        }

        if (req.getLastName() == null || req.getLastName().isEmpty()) {
            res.setSuccess(false);
            res.setMessage("Last name is required.");
            return res;
        }

        if (req.getPhoneNumber() == null || req.getPhoneNumber().isEmpty()) {
            res.setSuccess(false);
            res.setMessage("Phone number is required.");
            return res;
        } else if (!req.getPhoneNumber().matches("^\\d{10}$")) {
            res.setSuccess(false);
            res.setMessage("Phone number must be exactly 10 digits.");
            return res;
        }

        if (req.getPassword() == null || req.getPassword().isEmpty()) {
            res.setSuccess(false);
            res.setMessage("Password is required.");
            return res;
        }

        // Check if email is already registered
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            res.setSuccess(false);
            res.setMessage("Email already registered.");
            return res;
        }

        // Create and save the user
        UserModel user = new UserModel();
        user.setEmail(req.getEmail());
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setPasswordHash(SimplePasswordEncoder.encode(req.getPassword()));
        userRepository.save(user);

        res.setSuccess(true);
        res.setMessage("Signup successful!");
        return res;
    }

    public LoginResponse login(LoginRequest req) {
        LoginResponse res = new LoginResponse();

        // Validate email and password
        Optional<UserModel> userOpt = userRepository.findByEmail(req.getEmail());
        if (userOpt.isEmpty()) {
            res.setSuccess(false);
            res.setMessage("Invalid email or password.");
            return res;
        }

        UserModel user = userOpt.get();
        if (!SimplePasswordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            res.setSuccess(false);
            res.setMessage("Invalid email or password.");
            return res;
        }

        // Generate token + expiration
        String token = TokenUtil.generateToken();
        Instant expiresAt = TokenUtil.getExpirationTime(3600); // 1 hour

        user.setToken(token);
        user.setTokenExpiresAt(expiresAt);
        userRepository.save(user);

        // Populate response
        res.setSuccess(true);
        res.setMessage("Login successful!");
        res.setToken(token);
        res.setTokenExpiresAt(expiresAt);
        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setFirstName(user.getFirstName());
        res.setLastName(user.getLastName());
        res.setPhoneNumber(user.getPhoneNumber());

        return res;
    }


    public Optional<UserModel> getUserById(Long id) {
        return userRepository.findById(id);
    }


    public boolean validateToken(String token, UserModel user) {
        // Check if the token matches and is not expired
        return token.equals(user.getToken()) &&
                user.getTokenExpiresAt() != null &&
                user.getTokenExpiresAt().isAfter(Instant.now());
    }


    public ResponseEntity<?> updateUser(String userId, String authHeader, Map<String, String> updateRequest) {
        // 1. Validate session token
        String token = authHeader.replace("Bearer ", "");
        Optional<UserModel> userOpt = userRepository.findById(Long.parseLong(userId));
        if (userOpt.isEmpty() || !validateToken(token, userOpt.get())) {
            return ResponseEntity.status(401).body("Error: Invalid or expired token.");
        }

        UserModel user = userOpt.get();

        // 2. Verify current password
        String currentPassword = updateRequest.get("currentPassword");
        if (currentPassword == null || !SimplePasswordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return ResponseEntity.badRequest().body("Error: Current password is incorrect.");
        }

        // 3. Update user data
        user.setEmail(updateRequest.getOrDefault("email", user.getEmail()));
        user.setFirstName(updateRequest.getOrDefault("firstName", user.getFirstName()));
        user.setLastName(updateRequest.getOrDefault("lastName", user.getLastName()));
        user.setPhoneNumber(updateRequest.getOrDefault("phoneNumber", user.getPhoneNumber()));

        // 4. Update password only if provided
        String newPassword = updateRequest.get("password");
        String confirmPassword = updateRequest.get("confirmPassword");
        if (newPassword != null && !newPassword.isEmpty()) {
            if (!newPassword.equals(confirmPassword)) {
                return ResponseEntity.badRequest().body("Error: Passwords do not match.");
            }
            user.setPasswordHash(SimplePasswordEncoder.encode(newPassword));
        }

        // 5. Save and return updated user
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Profile updated successfully",
                "id", user.getId(),
                "email", user.getEmail(),
                "firstName", user.getFirstName(),
                "lastName", user.getLastName(),
                "phoneNumber", user.getPhoneNumber()
        ));
    }
}