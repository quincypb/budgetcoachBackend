package com.example.personalbudgettrackerbackend.utils;

import java.time.Instant;
import java.util.UUID;

public class TokenUtil {
    public static String generateToken() {
        return UUID.randomUUID().toString(); // basic random token
    }

    public static Instant getExpirationTime(int secondsFromNow) {
        return Instant.now().plusSeconds(secondsFromNow);
    }
}
