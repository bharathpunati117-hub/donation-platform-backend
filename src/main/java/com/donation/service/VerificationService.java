package com.donation.service;

import com.donation.model.User;
import com.donation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class VerificationService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Value("${app.verification.token.expiry}")
    private long tokenExpiryMillis;
    
    // Generate verification token for user
    public String generateVerificationToken(User user) {
        String token = UUID.randomUUID().toString();
        user.setVerificationToken(token);
        user.setVerificationTokenExpiryDate(LocalDateTime.now().plusSeconds(tokenExpiryMillis / 1000));
        userRepository.save(user);
        return token;
    }
    
    // Verify email with token
    public boolean verifyEmail(String token) {
        Optional<User> userOpt = userRepository.findByVerificationToken(token);
        
        if (userOpt.isEmpty()) {
            return false;
        }
        
        User user = userOpt.get();
        
        // Check if token is expired
        if (user.getVerificationTokenExpiryDate().isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // Verify the user
        user.setEmailVerified(true);
        user.setEmailVerifiedAt(LocalDateTime.now());
        user.setVerificationToken(null);
        user.setVerificationTokenExpiryDate(null);
        userRepository.save(user);
        
        // Send welcome email
        emailService.sendWelcomeEmail(user);
        
        return true;
    }
    
    // Resend verification email
    public void resendVerificationEmail(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        
        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        
        User user = userOpt.get();
        
        if (user.isEmailVerified()) {
            throw new RuntimeException("Email already verified");
        }
        
        String newToken = generateVerificationToken(user);
        emailService.sendVerificationEmail(user, newToken);
    }
    
    // Check if user's email is verified
    public boolean isEmailVerified(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        return userOpt.map(User::isEmailVerified).orElse(false);
    }
}