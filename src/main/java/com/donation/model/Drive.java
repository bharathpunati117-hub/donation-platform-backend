package com.donation.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "drives")
public class Drive {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String location;
    
    @Column(nullable = false)
    private LocalDateTime startDate;
    
    @Column(nullable = false)
    private LocalDateTime endDate;
    
    private String status = "UPCOMING";
    
    private String description;
    
    private Integer targetItems = 0;
    
    private Integer collectedItems = 0;
    
    private LocalDateTime createdAt = LocalDateTime.now();
    
    // ========== CONSTRUCTORS ==========
    public Drive() {}
    
    public Drive(Long id, String name, String location, LocalDateTime startDate, 
                 LocalDateTime endDate, String status, String description, 
                 Integer targetItems, Integer collectedItems, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.description = description;
        this.targetItems = targetItems;
        this.collectedItems = collectedItems;
        this.createdAt = createdAt;
    }
    
    // ========== GETTERS AND SETTERS ==========
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    
    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Integer getTargetItems() { return targetItems; }
    public void setTargetItems(Integer targetItems) { this.targetItems = targetItems; }
    
    public Integer getCollectedItems() { return collectedItems; }
    public void setCollectedItems(Integer collectedItems) { this.collectedItems = collectedItems; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    // ========== HELPER METHODS ==========
    public double getProgress() {
        if (targetItems == null || targetItems == 0) return 0;
        return (double) collectedItems / targetItems * 100;
    }
    
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return "ACTIVE".equals(status) && startDate.isBefore(now) && endDate.isAfter(now);
    }
    
    public boolean isTargetReached() {
        return collectedItems >= targetItems;
    }
}