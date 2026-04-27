package com.donation.service;

import com.donation.model.Request;
import com.donation.model.User;
import com.donation.repository.RequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RequestService {
    
    @Autowired
    private RequestRepository requestRepository;
    
    @Autowired
    private UserService userService;
    
    // Create new request
    public Request createRequest(Request request) {
        User currentUser = userService.getCurrentUser();
        
        if (currentUser.getRole() != User.Role.RECIPIENT) {
            throw new RuntimeException("Only recipients can create requests");
        }
        
        if (request.getItemName() == null || request.getItemName().trim().isEmpty()) {
            throw new RuntimeException("Item name is required");
        }
        
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new RuntimeException("Quantity must be greater than 0");
        }
        
        request.setRecipient(currentUser);
        request.setRequestDate(LocalDateTime.now());
        request.setStatus("PENDING");
        
        return requestRepository.save(request);
    }
    
    // Get request by ID
    public Request getRequestById(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
    }
    
    // Get current user's requests
    public List<Request> getMyRequests() {
        User currentUser = userService.getCurrentUser();
        return requestRepository.findByRecipient(currentUser);
    }
    
    // Get requests by status
    public List<Request> getRequestsByStatus(String status) {
        return requestRepository.findByStatus(status);
    }
    
    // Get requests by urgency
    public List<Request> getRequestsByUrgency(String urgency) {
        return requestRepository.findByUrgency(urgency);
    }
    
    // Get emergency requests
    public List<Request> getEmergencyRequests() {
        return requestRepository.findByUrgency("EMERGENCY");
    }
    
    // Update request status
    public Request updateRequestStatus(Long requestId, String newStatus) {
        Request request = getRequestById(requestId);
        request.setStatus(newStatus);
        return requestRepository.save(request);
    }
    
    // Add feedback to request
    public Request addFeedback(Long requestId, String feedback, Integer rating) {
        Request request = getRequestById(requestId);
        request.setFeedback(feedback);
        request.setRating(rating);
        return requestRepository.save(request);
    }
    
    // Get all pending requests
    public List<Request> getAllPendingRequests() {
        return requestRepository.findByStatus("PENDING");
    }
    
    // Get all requests
    public List<Request> getAllRequests() {
        return requestRepository.findAll();
    }
    
    // Cancel request
    public void cancelRequest(Long requestId) {
        Request request = getRequestById(requestId);
        if (request.getStatus().equals("PENDING")) {
            request.setStatus("CANCELLED");
            requestRepository.save(request);
        } else {
            throw new RuntimeException("Cannot cancel request that is already being processed");
        }
    }
    
    // Delete request
    public void deleteRequest(Long requestId) {
        requestRepository.deleteById(requestId);
    }
    
    // Count total requests
    public long countTotalRequests() {
        return requestRepository.count();
    }
    
    // Get request statistics
    public RequestStatistics getRequestStatistics() {
        RequestStatistics stats = new RequestStatistics();
        stats.setTotalRequests(requestRepository.count());
        stats.setPendingRequests(requestRepository.findByStatus("PENDING").size());
        stats.setApprovedRequests(requestRepository.findByStatus("APPROVED").size());
        stats.setDeliveredRequests(requestRepository.findByStatus("DELIVERED").size());
        stats.setEmergencyRequests(requestRepository.findByUrgency("EMERGENCY").size());
        stats.setUrgentRequests(requestRepository.findByUrgency("URGENT").size());
        
        // Calculate average rating
        List<Request> allRequests = requestRepository.findAll();
        double avgRating = 0;
        int count = 0;
        for (Request r : allRequests) {
            if (r.getRating() != null && r.getRating() > 0) {
                avgRating += r.getRating();
                count++;
            }
        }
        stats.setAverageRating(count > 0 ? avgRating / count : 0);
        
        return stats;
    }
    
    // Inner class for statistics
    public static class RequestStatistics {
        private long totalRequests;
        private int pendingRequests;
        private int approvedRequests;
        private int deliveredRequests;
        private int emergencyRequests;
        private int urgentRequests;
        private double averageRating;
        
        public long getTotalRequests() { return totalRequests; }
        public void setTotalRequests(long totalRequests) { this.totalRequests = totalRequests; }
        public int getPendingRequests() { return pendingRequests; }
        public void setPendingRequests(int pendingRequests) { this.pendingRequests = pendingRequests; }
        public int getApprovedRequests() { return approvedRequests; }
        public void setApprovedRequests(int approvedRequests) { this.approvedRequests = approvedRequests; }
        public int getDeliveredRequests() { return deliveredRequests; }
        public void setDeliveredRequests(int deliveredRequests) { this.deliveredRequests = deliveredRequests; }
        public int getEmergencyRequests() { return emergencyRequests; }
        public void setEmergencyRequests(int emergencyRequests) { this.emergencyRequests = emergencyRequests; }
        public int getUrgentRequests() { return urgentRequests; }
        public void setUrgentRequests(int urgentRequests) { this.urgentRequests = urgentRequests; }
        public double getAverageRating() { return averageRating; }
        public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    }
}