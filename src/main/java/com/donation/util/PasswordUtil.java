package com.donation.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordUtil {
    
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    // Encode password
    public static String encodePassword(String rawPassword) {
        return encoder.encode(rawPassword);
    }
    
    // Verify password
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
    
    // Generate random password
    public static String generateRandomPassword() {
        return java.util.UUID.randomUUID().toString().substring(0, 8);
    }
}