package com.donation.controller;

import com.donation.dto.ApiResponse;
import com.donation.model.Donation;
import com.donation.model.User;
import com.donation.repository.DonationRepository;
import com.donation.repository.UserRepository;
import com.donation.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donor")
public class DonorController {
    
    @Autowired
    private DonationRepository donationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private User getCurrentUser(String token) {
        String jwt = token.substring(7);
        String email = jwtUtil.extractUsername(jwt);
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    @PostMapping("/donations")
    public ResponseEntity<?> createDonation(@RequestBody Donation donation,
                                            @RequestHeader("Authorization") String token) {
        User donor = getCurrentUser(token);
        donation.setDonor(donor);
        donation.setStatus("PENDING");
        Donation saved = donationRepository.save(donation);
        return ResponseEntity.ok(ApiResponse.success("Donation created", saved));
    }
    
    @GetMapping("/donations")
    public ResponseEntity<?> getMyDonations(@RequestHeader("Authorization") String token) {
        User donor = getCurrentUser(token);
        List<Donation> donations = donationRepository.findByDonor(donor);
        return ResponseEntity.ok(ApiResponse.success("My donations fetched", donations));
    }
}