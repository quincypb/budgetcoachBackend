package com.example.personalbudgettrackerbackend.utils;

public class SimplePasswordEncoder {

    // Encodes a password by shifting characters and appending UTF values
    public static String encode(String input) {
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            char shifted = (char) (c - 2);
            int utf = (int) shifted;
            sb.append(shifted).append(utf);
        }
        return sb.toString();
    }

    // Decodes the encoded password
    public static String decode(String encoded) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < encoded.length(); ) {
            char shifted = encoded.charAt(i); // Get the shifted character
            i++; // Move to the UTF value
            while (i < encoded.length() && Character.isDigit(encoded.charAt(i))) {
                i++; // Skip the UTF value
            }
            sb.append((char) (shifted + 2)); // Reverse the shift
        }
        return sb.toString();
    }

    // Verifies if the raw password matches the encoded password
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encode(rawPassword).equals(encodedPassword);
    }
}