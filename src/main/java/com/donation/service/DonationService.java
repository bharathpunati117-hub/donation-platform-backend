package com.donation.service;

import com.donation.model.Donation;
import com.donation.model.User;
import com.donation.repository.DonationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DonationService {
    
    @Autowired
    private DonationRepository donationRepository;
    
    @Autowired
    private UserService userService;
    
    // Create new donation
    public Donation createDonation(Donation donation) {
        User currentUser = userService.getCurrentUser();
        
        if (donation.getItemName() == null || donation.getItemName().trim().isEmpty()) {
            throw new RuntimeException("Item name is required");
        }
        
        if (donation.getQuantity() == null || donation.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }
        
        donation.setDonor(currentUser);
        donation.setDonationDate(LocalDateTime.now());
        donation.setStatus("PENDING");
        
        return donationRepository.save(donation);
    }
    
    // Get donation by ID
    public Donation getDonationById(Long id) {
        return donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found"));
    }
    
    // Get all donations by donor
    public List<Donation> getDonationsByDonor(User donor) {
        return donationRepository.findByDonor(donor);
    }
    
    // Get current user's donations
    public List<Donation> getMyDonations() {
        User currentUser = userService.getCurrentUser();
        return donationRepository.findByDonor(currentUser);
    }
    
    // Get donations by status
    public List<Donation> getDonationsByStatus(String status) {
        return donationRepository.findByStatus(status);
    }
    
    // Update donation status
    public Donation updateDonationStatus(Long donationId, String newStatus) {
        Donation donation = getDonationById(donationId);
        donation.setStatus(newStatus);
        return donationRepository.save(donation);
    }
    
    // Get all donations
    public List<Donation> getAllDonations() {
        return donationRepository.findAll();
    }
    
    // Cancel donation
    public void cancelDonation(Long donationId) {
        Donation donation = getDonationById(donationId);
        if (donation.getStatus().equals("PENDING")) {
            donation.setStatus("CANCELLED");
            donationRepository.save(donation);
        } else {
            throw new RuntimeException("Cannot cancel donation that is already processed");
        }
    }
    
    // Delete donation
    public void deleteDonation(Long donationId) {
        donationRepository.deleteById(donationId);
    }
    
    // Get donation statistics
    public DonationStatistics getDonationStatistics() {
        DonationStatistics stats = new DonationStatistics();
        stats.setTotalDonations(donationRepository.count());
        
        List<Donation> pending = donationRepository.findByStatus("PENDING");
        stats.setPendingDonations(pending != null ? pending.size() : 0);
        
        List<Donation> delivered = donationRepository.findByStatus("DELIVERED");
        stats.setDeliveredDonations(delivered != null ? delivered.size() : 0);
        
        List<Donation> allDonations = donationRepository.findAll();
        int totalItems = 0;
        for (Donation d : allDonations) {
            if (d.getQuantity() != null) {
                totalItems += d.getQuantity();
            }
        }
        stats.setTotalItems(totalItems);
        
        return stats;
    }
    
    // Count total donations
    public long countTotalDonations() {
        return donationRepository.count();
    }
    
    // Inner class for statistics
    public static class DonationStatistics {
        private long totalDonations;
        private int totalItems;
        private int pendingDonations;
        private int deliveredDonations;
        
        public long getTotalDonations() { return totalDonations; }
        public void setTotalDonations(long totalDonations) { this.totalDonations = totalDonations; }
        public int getTotalItems() { return totalItems; }
        public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
        public int getPendingDonations() { return pendingDonations; }
        public void setPendingDonations(int pendingDonations) { this.pendingDonations = pendingDonations; }
        public int getDeliveredDonations() { return deliveredDonations; }
        public void setDeliveredDonations(int deliveredDonations) { this.deliveredDonations = deliveredDonations; }
    }
}