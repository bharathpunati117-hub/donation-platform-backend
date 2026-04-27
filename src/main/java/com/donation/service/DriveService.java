package com.donation.service;

import com.donation.model.Drive;
import com.donation.repository.DriveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DriveService {
    
    @Autowired
    private DriveRepository driveRepository;
    
    // Create new donation drive
    public Drive createDrive(Drive drive) {
        drive.setStatus("UPCOMING");
        drive.setCollectedItems(0);
        drive.setCreatedAt(LocalDateTime.now());
        return driveRepository.save(drive);
    }
    
    // Get drive by ID
    public Drive getDriveById(Long id) {
        return driveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drive not found"));
    }
    
    // Get all drives
    public List<Drive> getAllDrives() {
        return driveRepository.findAll();
    }
    
    // Get active drives
    public List<Drive> getActiveDrives() {
        return driveRepository.findActiveDrives();
    }
    
    // Get drives by status
    public List<Drive> getDrivesByStatus(String status) {
        return driveRepository.findByStatus(status);
    }
    
    // Update drive
    public Drive updateDrive(Long id, Drive updatedDrive) {
        Drive existingDrive = getDriveById(id);
        existingDrive.setName(updatedDrive.getName());
        existingDrive.setLocation(updatedDrive.getLocation());
        existingDrive.setStartDate(updatedDrive.getStartDate());
        existingDrive.setEndDate(updatedDrive.getEndDate());
        existingDrive.setDescription(updatedDrive.getDescription());
        existingDrive.setTargetItems(updatedDrive.getTargetItems());
        return driveRepository.save(existingDrive);
    }
    
    // Update drive status
    public Drive updateDriveStatus(Long id, String status) {
        Drive drive = getDriveById(id);
        drive.setStatus(status);
        return driveRepository.save(drive);
    }
    
    // Delete drive
    public void deleteDrive(Long id) {
        driveRepository.deleteById(id);
    }
    
    // Get drive progress percentage
    public double getDriveProgress(Long driveId) {
        Drive drive = getDriveById(driveId);
        if (drive.getTargetItems() == 0) return 0;
        return (double) drive.getCollectedItems() / drive.getTargetItems() * 100;
    }
    
    // Get total collected items
    public Integer getTotalCollectedItems() {
        return driveRepository.getTotalCollectedItems();
    }
    
    // Get total target items
    public Integer getTotalTargetItems() {
        return driveRepository.getTotalTargetItems();
    }
    
    // Count total drives
    public long countTotalDrives() {
        return driveRepository.count();
    }
}