package com.example.personalbudgettrackerbackend.repositories;

import com.example.personalbudgettrackerbackend.models.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserModel, Long> {
    Optional<UserModel> findByEmail(String email);
}