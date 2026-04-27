package com.donation.controller;

import com.donation.dto.ApiResponse;
import com.donation.model.Donation;
import com.donation.model.Drive;
import com.donation.model.Request;
import com.donation.model.User;
import com.donation.repository.DonationRepository;
import com.donation.repository.DriveRepository;
import com.donation.repository.RequestRepository;
import com.donation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DonationRepository donationRepository;
    
    @Autowired
    private RequestRepository requestRepository;
    
    @Autowired
    private DriveRepository driveRepository;
    
    // ==================== USER MANAGEMENT ====================
    
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            user.setPassword(null);
        }
        return ResponseEntity.ok(ApiResponse.success("Users fetched", users));
    }
    
    @GetMapping("/users/role/{role}")
    public ResponseEntity<?> getUsersByRole(@PathVariable String role) {
        User.Role userRole = User.Role.valueOf(role.toUpperCase());
        List<User> users = userRepository.findByRole(userRole);
        for (User user : users) {
            user.setPassword(null);
        }
        return ResponseEntity.ok(ApiResponse.success("Users fetched by role", users));
    }
    
    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestParam boolean active) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(active);
        User updated = userRepository.save(user);
        updated.setPassword(null);
        return ResponseEntity.ok(ApiResponse.success("User status updated", updated));
    }
    
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }
    
    // ==================== DONATION MANAGEMENT ====================
    
    @GetMapping("/donations")
    public ResponseEntity<?> getAllDonations() {
        List<Donation> donations = donationRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Donations fetched", donations));
    }
    
    @PutMapping("/donations/{id}/status")
    public ResponseEntity<?> updateDonationStatus(@PathVariable Long id, @RequestParam String status) {
        Donation donation = donationRepository.findById(id).orElseThrow(() -> new RuntimeException("Donation not found"));
        donation.setStatus(status);
        Donation updated = donationRepository.save(donation);
        return ResponseEntity.ok(ApiResponse.success("Donation status updated", updated));
    }
    
    // ==================== REQUEST MANAGEMENT ====================
    
    @GetMapping("/requests")
    public ResponseEntity<?> getAllRequests() {
        List<Request> requests = requestRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Requests fetched", requests));
    }
    
    @GetMapping("/requests/emergency")
    public ResponseEntity<?> getEmergencyRequests() {
        List<Request> requests = requestRepository.findByUrgency("EMERGENCY");
        return ResponseEntity.ok(ApiResponse.success("Emergency requests fetched", requests));
    }
    
    @PutMapping("/requests/{id}/status")
    public ResponseEntity<?> updateRequestStatus(@PathVariable Long id, @RequestParam String status) {
        Request request = requestRepository.findById(id).orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus(status);
        Request updated = requestRepository.save(request);
        return ResponseEntity.ok(ApiResponse.success("Request status updated", updated));
    }
    
    // ==================== DRIVE MANAGEMENT ====================
    
    @GetMapping("/drives")
    public ResponseEntity<?> getAllDrives() {
        List<Drive> drives = driveRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Drives fetched", drives));
    }
    
    @GetMapping("/drives/active")
    public ResponseEntity<?> getActiveDrives() {
        List<Drive> drives = driveRepository.findActiveDrives();
        return ResponseEntity.ok(ApiResponse.success("Active drives fetched", drives));
    }
    
    @PostMapping("/drives")
    public ResponseEntity<?> createDrive(@RequestBody Drive drive) {
        drive.setStatus("UPCOMING");
        drive.setCollectedItems(0);
        Drive saved = driveRepository.save(drive);
        return ResponseEntity.ok(ApiResponse.success("Drive created", saved));
    }
    
    @PutMapping("/drives/{id}")
    public ResponseEntity<?> updateDrive(@PathVariable Long id, @RequestBody Drive driveDetails) {
        Drive drive = driveRepository.findById(id).orElseThrow(() -> new RuntimeException("Drive not found"));
        drive.setName(driveDetails.getName());
        drive.setLocation(driveDetails.getLocation());
        drive.setStartDate(driveDetails.getStartDate());
        drive.setEndDate(driveDetails.getEndDate());
        drive.setTargetItems(driveDetails.getTargetItems());
        Drive updated = driveRepository.save(drive);
        return ResponseEntity.ok(ApiResponse.success("Drive updated", updated));
    }
    
    @DeleteMapping("/drives/{id}")
    public ResponseEntity<?> deleteDrive(@PathVariable Long id) {
        driveRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Drive deleted", null));
    }
    
    // ==================== STATISTICS ====================
    
    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalDonors", userRepository.findByRole(User.Role.DONOR).size());
        stats.put("totalRecipients", userRepository.findByRole(User.Role.RECIPIENT).size());
        stats.put("totalDonations", donationRepository.count());
        stats.put("totalRequests", requestRepository.count());
        stats.put("totalDrives", driveRepository.count());
        stats.put("activeDrives", driveRepository.findActiveDrives().size());
        stats.put("totalCollectedItems", driveRepository.getTotalCollectedItems());
        stats.put("totalTargetItems", driveRepository.getTotalTargetItems());
        return ResponseEntity.ok(ApiResponse.success("Statistics fetched", stats));
    }
}