package com.donation.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
public class Delivery {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Long requestId;
    
    private Long donationId;
    
    @ManyToOne
    @JoinColumn(name = "logistics_id")
    private User logisticsCoordinator;
    
    private String status = "PENDING";
    
    private String pickupAddress;
    
    private String deliveryAddress;
    
    private String itemName;
    
    private Integer quantity;
    
    private LocalDateTime pickupTime;
    
    private LocalDateTime inTransitTime;
    
    private LocalDateTime estimatedDeliveryTime;
    
    private LocalDateTime actualDeliveryTime;
    
    private String trackingId;
    
    private String currentLocation;
    
    private String notes;
    
    private LocalDateTime createdAt;
    
    // ========== CONSTRUCTORS ==========
    public Delivery() {}
    
    public Delivery(Long id, Long requestId, Long donationId, User logisticsCoordinator, 
                    String status, String pickupAddress, String deliveryAddress, 
                    String itemName, Integer quantity, LocalDateTime pickupTime, 
                    LocalDateTime inTransitTime, LocalDateTime estimatedDeliveryTime, 
                    LocalDateTime actualDeliveryTime, String trackingId, 
                    String currentLocation, String notes, LocalDateTime createdAt) {
        this.id = id;
        this.requestId = requestId;
        this.donationId = donationId;
        this.logisticsCoordinator = logisticsCoordinator;
        this.status = status;
        this.pickupAddress = pickupAddress;
        this.deliveryAddress = deliveryAddress;
        this.itemName = itemName;
        this.quantity = quantity;
        this.pickupTime = pickupTime;
        this.inTransitTime = inTransitTime;
        this.estimatedDeliveryTime = estimatedDeliveryTime;
        this.actualDeliveryTime = actualDeliveryTime;
        this.trackingId = trackingId;
        this.currentLocation = currentLocation;
        this.notes = notes;
        this.createdAt = createdAt;
    }
    
    // ========== GETTERS AND SETTERS ==========
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    
    public Long getDonationId() { return donationId; }
    public void setDonationId(Long donationId) { this.donationId = donationId; }
    
    public User getLogisticsCoordinator() { return logisticsCoordinator; }
    public void setLogisticsCoordinator(User logisticsCoordinator) { this.logisticsCoordinator = logisticsCoordinator; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }
    
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public LocalDateTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalDateTime pickupTime) { this.pickupTime = pickupTime; }
    
    public LocalDateTime getInTransitTime() { return inTransitTime; }
    public void setInTransitTime(LocalDateTime inTransitTime) { this.inTransitTime = inTransitTime; }
    
    public LocalDateTime getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public void setEstimatedDeliveryTime(LocalDateTime estimatedDeliveryTime) { this.estimatedDeliveryTime = estimatedDeliveryTime; }
    
    public LocalDateTime getActualDeliveryTime() { return actualDeliveryTime; }
    public void setActualDeliveryTime(LocalDateTime actualDeliveryTime) { this.actualDeliveryTime = actualDeliveryTime; }
    
    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }
    
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}