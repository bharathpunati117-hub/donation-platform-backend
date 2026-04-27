package com.donation.service;

import com.donation.model.Delivery;
import com.donation.model.Inventory;
import com.donation.model.User;
import com.donation.repository.DeliveryRepository;
import com.donation.repository.InventoryRepository;
import com.donation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LogisticsService {
    
    @Autowired
    private InventoryRepository inventoryRepository;
    
    @Autowired
    private DeliveryRepository deliveryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService;
    
    // ========== INVENTORY MANAGEMENT ==========
    
    public Inventory addInventoryItem(Inventory inventory) {
        inventory.setLastUpdated(LocalDateTime.now());
        if (inventory.getQuantity() <= 0) {
            inventory.setStatus("OUT_OF_STOCK");
        } else if (inventory.getQuantity() < 50) {
            inventory.setStatus("LOW_STOCK");
        } else {
            inventory.setStatus("IN_STOCK");
        }
        return inventoryRepository.save(inventory);
    }
    
    public Inventory updateInventoryQuantity(Long inventoryId, int newQuantity) {
        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventory item not found"));
        
        inventory.setQuantity(newQuantity);
        inventory.setLastUpdated(LocalDateTime.now());
        
        if (newQuantity <= 0) {
            inventory.setStatus("OUT_OF_STOCK");
        } else if (newQuantity < 50) {
            inventory.setStatus("LOW_STOCK");
        } else {
            inventory.setStatus("IN_STOCK");
        }
        
        return inventoryRepository.save(inventory);
    }
    
    public Inventory getInventoryById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory item not found"));
    }
    
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }
    
    public List<Inventory> getLowStockItems() {
        return inventoryRepository.findByStatus("LOW_STOCK");
    }
    
    public void deleteInventoryItem(Long id) {
        inventoryRepository.deleteById(id);
    }
    
    // ========== DELIVERY MANAGEMENT ==========
    
    public Delivery createDelivery(Delivery delivery) {
        delivery.setStatus("PENDING");
        delivery.setTrackingId(generateTrackingId());
        delivery.setCreatedAt(LocalDateTime.now());
        return deliveryRepository.save(delivery);
    }
    
    public Delivery getDeliveryById(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));
    }
    
    public List<Delivery> getAllDeliveries() {
        return deliveryRepository.findAll();
    }
    
    public List<Delivery> getDeliveriesByStatus(String status) {
        return deliveryRepository.findByStatus(status);
    }
    
    public List<Delivery> getDeliveriesByLogisticsCoordinator(Long logisticsId) {
        User logistics = userRepository.findById(logisticsId)
                .orElseThrow(() -> new RuntimeException("Logistics coordinator not found"));
        return deliveryRepository.findByLogisticsCoordinator(logistics);
    }
    
    public Delivery updateDeliveryStatus(Long deliveryId, String status) {
        Delivery delivery = getDeliveryById(deliveryId);
        delivery.setStatus(status);
        
        switch (status) {
            case "PICKED_UP":
                delivery.setPickupTime(LocalDateTime.now());
                break;
            case "IN_TRANSIT":
                delivery.setInTransitTime(LocalDateTime.now());
                break;
            case "DELIVERED":
                delivery.setActualDeliveryTime(LocalDateTime.now());
                break;
        }
        
        return deliveryRepository.save(delivery);
    }
    
    public Delivery assignDelivery(Long deliveryId, Long logisticsId) {
        Delivery delivery = getDeliveryById(deliveryId);
        User logistics = userRepository.findById(logisticsId)
                .orElseThrow(() -> new RuntimeException("Logistics coordinator not found"));
        
        delivery.setLogisticsCoordinator(logistics);
        delivery.setStatus("ASSIGNED");
        return deliveryRepository.save(delivery);
    }
    
    public Delivery trackDelivery(String trackingId) {
        return deliveryRepository.findByTrackingId(trackingId)
                .orElseThrow(() -> new RuntimeException("Delivery not found with tracking ID: " + trackingId));
    }
    
    public void deleteDelivery(Long id) {
        deliveryRepository.deleteById(id);
    }
    
    private String generateTrackingId() {
        return "DON-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    // ========== STATISTICS ==========
    
    public DeliveryStatistics getDeliveryStatistics() {
        DeliveryStatistics stats = new DeliveryStatistics();
        stats.setTotalDeliveries(deliveryRepository.count());
        stats.setPendingDeliveries(deliveryRepository.findByStatus("PENDING").size());
        stats.setInTransitDeliveries(deliveryRepository.findByStatus("IN_TRANSIT").size());
        stats.setDeliveredDeliveries(deliveryRepository.findByStatus("DELIVERED").size());
        stats.setCancelledDeliveries(deliveryRepository.findByStatus("CANCELLED").size());
        return stats;
    }
    
    public InventoryStatistics getInventoryStatistics() {
        InventoryStatistics stats = new InventoryStatistics();
        List<Inventory> allInventory = inventoryRepository.findAll();
        
        int totalItems = 0;
        for (Inventory item : allInventory) {
            totalItems += item.getQuantity();
        }
        
        stats.setTotalItems(totalItems);
        stats.setTotalCategories(allInventory.size());
        stats.setLowStockItems(inventoryRepository.findByStatus("LOW_STOCK").size());
        stats.setOutOfStockItems(inventoryRepository.findByStatus("OUT_OF_STOCK").size());
        
        return stats;
    }
    
    // Statistics inner classes
    public static class DeliveryStatistics {
        private long totalDeliveries;
        private int pendingDeliveries;
        private int inTransitDeliveries;
        private int deliveredDeliveries;
        private int cancelledDeliveries;
        
        public long getTotalDeliveries() { return totalDeliveries; }
        public void setTotalDeliveries(long totalDeliveries) { this.totalDeliveries = totalDeliveries; }
        public int getPendingDeliveries() { return pendingDeliveries; }
        public void setPendingDeliveries(int pendingDeliveries) { this.pendingDeliveries = pendingDeliveries; }
        public int getInTransitDeliveries() { return inTransitDeliveries; }
        public void setInTransitDeliveries(int inTransitDeliveries) { this.inTransitDeliveries = inTransitDeliveries; }
        public int getDeliveredDeliveries() { return deliveredDeliveries; }
        public void setDeliveredDeliveries(int deliveredDeliveries) { this.deliveredDeliveries = deliveredDeliveries; }
        public int getCancelledDeliveries() { return cancelledDeliveries; }
        public void setCancelledDeliveries(int cancelledDeliveries) { this.cancelledDeliveries = cancelledDeliveries; }
    }
    
    public static class InventoryStatistics {
        private int totalItems;
        private int totalCategories;
        private int lowStockItems;
        private int outOfStockItems;
        
        public int getTotalItems() { return totalItems; }
        public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
        public int getTotalCategories() { return totalCategories; }
        public void setTotalCategories(int totalCategories) { this.totalCategories = totalCategories; }
        public int getLowStockItems() { return lowStockItems; }
        public void setLowStockItems(int lowStockItems) { this.lowStockItems = lowStockItems; }
        public int getOutOfStockItems() { return outOfStockItems; }
        public void setOutOfStockItems(int outOfStockItems) { this.outOfStockItems = outOfStockItems; }
    }
}