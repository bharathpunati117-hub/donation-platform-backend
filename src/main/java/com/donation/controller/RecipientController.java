package com.donation.controller;

import com.donation.dto.ApiResponse;
import com.donation.model.Request;
import com.donation.model.User;
import com.donation.repository.RequestRepository;
import com.donation.repository.UserRepository;
import com.donation.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recipient")
public class RecipientController {
    
    @Autowired
    private RequestRepository requestRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private User getCurrentUser(String token) {
        String jwt = token.substring(7);
        String email = jwtUtil.extractUsername(jwt);
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    @PostMapping("/requests")
    public ResponseEntity<?> createRequest(@RequestBody Request request,
                                           @RequestHeader("Authorization") String token) {
        User recipient = getCurrentUser(token);
        request.setRecipient(recipient);
        request.setStatus("PENDING");
        Request saved = requestRepository.save(request);
        return ResponseEntity.ok(ApiResponse.success("Request created", saved));
    }
    
    @GetMapping("/requests")
    public ResponseEntity<?> getMyRequests(@RequestHeader("Authorization") String token) {
        User recipient = getCurrentUser(token);
        List<Request> requests = requestRepository.findByRecipient(recipient);
        return ResponseEntity.ok(ApiResponse.success("My requests fetched", requests));
    }
}