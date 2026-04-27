package com.donation.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
public class Inventory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String itemName;
    
    @Column(nullable = false)
    private Integer quantity;
    
    private String category;
    
    private String location;
    
    private String status = "IN_STOCK";
    
    private LocalDateTime lastUpdated = LocalDateTime.now();
    
    // ========== CONSTRUCTORS ==========
    public Inventory() {}
    
    public Inventory(Long id, String itemName, Integer quantity, String category, 
                     String location, String status, LocalDateTime lastUpdated) {
        this.id = id;
        this.itemName = itemName;
        this.quantity = quantity;
        this.category = category;
        this.location = location;
        this.status = status;
        this.lastUpdated = lastUpdated;
    }
    
    // ========== GETTERS AND SETTERS ==========
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}