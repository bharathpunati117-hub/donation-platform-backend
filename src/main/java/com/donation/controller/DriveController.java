package com.donation.controller;

import com.donation.dto.ApiResponse;
import com.donation.model.Drive;
import com.donation.repository.DriveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/drives")
public class DriveController {
    
    @Autowired
    private DriveRepository driveRepository;
    
    // Get all drives
    @GetMapping
    public ResponseEntity<?> getAllDrives() {
        List<Drive> drives = driveRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Drives fetched successfully", drives));
    }
    
    // Get drive by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getDriveById(@PathVariable Long id) {
        Drive drive = driveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drive not found"));
        return ResponseEntity.ok(ApiResponse.success("Drive fetched", drive));
    }
    
    // Get active drives
    @GetMapping("/active")
    public ResponseEntity<?> getActiveDrives() {
        List<Drive> activeDrives = driveRepository.findActiveDrives();
        return ResponseEntity.ok(ApiResponse.success("Active drives fetched", activeDrives));
    }
    
    // Get upcoming drives
    @GetMapping("/upcoming")
    public ResponseEntity<?> getUpcomingDrives() {
        List<Drive> upcomingDrives = driveRepository.findUpcomingDrives();
        return ResponseEntity.ok(ApiResponse.success("Upcoming drives fetched", upcomingDrives));
    }
    
    // Get completed drives
    @GetMapping("/completed")
    public ResponseEntity<?> getCompletedDrives() {
        List<Drive> completedDrives = driveRepository.findCompletedDrives();
        return ResponseEntity.ok(ApiResponse.success("Completed drives fetched", completedDrives));
    }
    
    // Get drives by status
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getDrivesByStatus(@PathVariable String status) {
        List<Drive> drives = driveRepository.findByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Drives fetched by status", drives));
    }
    
    // Get drives by location
    @GetMapping("/location/{location}")
    public ResponseEntity<?> getDrivesByLocation(@PathVariable String location) {
        List<Drive> drives = driveRepository.findByLocationContaining(location);
        return ResponseEntity.ok(ApiResponse.success("Drives fetched by location", drives));
    }
    
    // Create new drive
    @PostMapping
    public ResponseEntity<?> createDrive(@RequestBody Drive drive) {
        drive.setStatus("UPCOMING");
        drive.setCollectedItems(0);
        drive.setCreatedAt(LocalDateTime.now());
        
        Drive saved = driveRepository.save(drive);
        return ResponseEntity.ok(ApiResponse.success("Drive created successfully", saved));
    }
    
    // Update drive
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDrive(@PathVariable Long id, @RequestBody Drive driveDetails) {
        Drive drive = driveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drive not found"));
        
        drive.setName(driveDetails.getName());
        drive.setLocation(driveDetails.getLocation());
        drive.setStartDate(driveDetails.getStartDate());
        drive.setEndDate(driveDetails.getEndDate());
        drive.setDescription(driveDetails.getDescription());
        drive.setTargetItems(driveDetails.getTargetItems());
        
        Drive updated = driveRepository.save(drive);
        return ResponseEntity.ok(ApiResponse.success("Drive updated successfully", updated));
    }
    
    // Update drive status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateDriveStatus(@PathVariable Long id, @RequestParam String status) {
        Drive drive = driveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drive not found"));
        
        drive.setStatus(status);
        Drive updated = driveRepository.save(drive);
        return ResponseEntity.ok(ApiResponse.success("Drive status updated", updated));
    }
    
    // Add collected items to drive
    @PatchMapping("/{id}/add-collected")
    public ResponseEntity<?> addCollectedItems(@PathVariable Long id, @RequestParam Integer additionalItems) {
        Drive drive = driveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drive not found"));
        
        drive.setCollectedItems(drive.getCollectedItems() + additionalItems);
        
        // Auto-update status if target reached
        if (drive.getCollectedItems() >= drive.getTargetItems()) {
            drive.setStatus("COMPLETED");
        }
        
        Drive updated = driveRepository.save(drive);
        return ResponseEntity.ok(ApiResponse.success("Collected items added successfully", updated));
    }
    
    // Delete drive
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDrive(@PathVariable Long id) {
        driveRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Drive deleted successfully", null));
    }
    
    // Get drive statistics
    @GetMapping("/statistics")
    public ResponseEntity<?> getDriveStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDrives", driveRepository.count());
        stats.put("activeDrives", driveRepository.findByStatus("ACTIVE").size());
        stats.put("upcomingDrives", driveRepository.findByStatus("UPCOMING").size());
        stats.put("completedDrives", driveRepository.findByStatus("COMPLETED").size());
        stats.put("totalCollectedItems", driveRepository.getTotalCollectedItems());
        stats.put("totalTargetItems", driveRepository.getTotalTargetItems());
        stats.put("averageCollectedItems", driveRepository.getAverageCollectedItems());
        stats.put("averageTargetItems", driveRepository.getAverageTargetItems());
        
        return ResponseEntity.ok(ApiResponse.success("Drive statistics fetched", stats));
    }
    
    // Get drive progress
    @GetMapping("/{id}/progress")
    public ResponseEntity<?> getDriveProgress(@PathVariable Long id) {
        Drive drive = driveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drive not found"));
        
        Map<String, Object> progress = new HashMap<>();
        progress.put("driveName", drive.getName());
        progress.put("collectedItems", drive.getCollectedItems());
        progress.put("targetItems", drive.getTargetItems());
        progress.put("progress", drive.getProgress());
        progress.put("status", drive.getStatus());
        progress.put("remaining", drive.getTargetItems() - drive.getCollectedItems());
        
        return ResponseEntity.ok(ApiResponse.success("Drive progress fetched", progress));
    }
}