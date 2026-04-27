package com.donation.controller;

import com.donation.dto.ApiResponse;
import com.donation.dto.AuthResponse;
import com.donation.dto.LoginRequest;
import com.donation.dto.RegisterRequest;
import com.donation.model.User;
import com.donation.repository.UserRepository;
import com.donation.security.JwtUtil;
import com.donation.service.EmailService;
import com.donation.service.VerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private VerificationService verificationService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Check if email is verified
            if (!verificationService.isEmailVerified(request.getEmail())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Please verify your email first. Check your inbox for verification link."));
            }
            
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            
            User user = userRepository.findByEmail(request.getEmail()).get();
            String token = jwtUtil.generateToken(user.getEmail());
            
            AuthResponse response = new AuthResponse(
                token, 
                user.getId(), 
                user.getEmail(), 
                user.getRole().name(),
                "Login successful"
            );
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid email or password"));
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Email already exists"));
        }
        
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setActive(true);
        user.setEmailVerified(false);  // Not verified yet
        
        User savedUser = userRepository.save(user);
        
        // Generate and send verification email
        String token = verificationService.generateVerificationToken(savedUser);
        emailService.sendVerificationEmail(savedUser, token);
        
        savedUser.setPassword(null);
        
        return ResponseEntity.ok(ApiResponse.success("User registered successfully. Please check your email for verification link.", savedUser));
    }
    
    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        boolean verified = verificationService.verifyEmail(token);
        
        if (verified) {
            return ResponseEntity.ok(ApiResponse.success("Email verified successfully! You can now login.", null));
        } else {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid or expired verification token"));
        }
    }
    
    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerification(@RequestParam String email) {
        try {
            verificationService.resendVerificationEmail(email);
            return ResponseEntity.ok(ApiResponse.success("Verification email sent. Please check your inbox.", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestHeader(value = "Authorization", required = false) String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid token"));
        }
        
        try {
            String jwt = token.substring(7);
            String email = jwtUtil.extractUsername(jwt);
            User user = userRepository.findByEmail(email).get();
            user.setPassword(null);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid token"));
        }
    }
    
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        try {
            User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            String resetToken = verificationService.generateVerificationToken(user);
            emailService.sendPasswordResetEmail(user, resetToken);
            
            return ResponseEntity.ok(ApiResponse.success("Password reset email sent. Please check your inbox.", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestParam String token, @RequestParam String newPassword) {
        try {
            boolean isValid = verificationService.verifyEmail(token);
            
            if (!isValid) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Invalid or expired reset token"));
            }
            
            // Find user by token
            User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setVerificationToken(null);
            user.setVerificationTokenExpiryDate(null);
            userRepository.save(user);
            
            return ResponseEntity.ok(ApiResponse.success("Password reset successfully. You can now login.", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}