package com.donation.controller;

import com.donation.dto.ApiResponse;
import com.donation.model.Delivery;
import com.donation.model.Inventory;
import com.donation.model.User;
import com.donation.repository.DeliveryRepository;
import com.donation.repository.InventoryRepository;
import com.donation.repository.UserRepository;
import com.donation.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/logistics")
public class LogisticsController {
    
    @Autowired
    private InventoryRepository inventoryRepository;
    
    @Autowired
    private DeliveryRepository deliveryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private User getCurrentUser(String token) {
        String jwt = token.substring(7);
        String email = jwtUtil.extractUsername(jwt);
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    // Inventory
    @GetMapping("/inventory")
    public ResponseEntity<?> getAllInventory() {
        List<Inventory> inventory = inventoryRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Inventory fetched", inventory));
    }
    
    @PostMapping("/inventory")
    public ResponseEntity<?> addInventory(@RequestBody Inventory inventory) {
        inventory.setLastUpdated(LocalDateTime.now());
        if (inventory.getQuantity() < 50) {
            inventory.setStatus("LOW_STOCK");
        } else {
            inventory.setStatus("IN_STOCK");
        }
        Inventory saved = inventoryRepository.save(inventory);
        return ResponseEntity.ok(ApiResponse.success("Inventory added", saved));
    }
    
    // Deliveries
    @GetMapping("/deliveries")
    public ResponseEntity<?> getAllDeliveries() {
        List<Delivery> deliveries = deliveryRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Deliveries fetched", deliveries));
    }
    
    @PostMapping("/deliveries")
    public ResponseEntity<?> createDelivery(@RequestBody Delivery delivery,
                                            @RequestHeader("Authorization") String token) {
        User logistics = getCurrentUser(token);
        String trackingId = "DON-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        delivery.setTrackingId(trackingId);
        delivery.setStatus("PENDING");
        delivery.setCreatedAt(LocalDateTime.now());
        delivery.setLogisticsCoordinator(logistics);
        Delivery saved = deliveryRepository.save(delivery);
        return ResponseEntity.ok(ApiResponse.success("Delivery created", saved));
    }
    
    @PutMapping("/deliveries/{id}/status")
    public ResponseEntity<?> updateDeliveryStatus(@PathVariable Long id, @RequestParam String status) {
        Delivery delivery = deliveryRepository.findById(id).orElseThrow(() -> new RuntimeException("Delivery not found"));
        delivery.setStatus(status);
        Delivery updated = deliveryRepository.save(delivery);
        return ResponseEntity.ok(ApiResponse.success("Status updated", updated));
    }
    
    @GetMapping("/deliveries/my-tasks")
    public ResponseEntity<?> getMyTasks(@RequestHeader("Authorization") String token) {
        User logistics = getCurrentUser(token);
        List<Delivery> deliveries = deliveryRepository.findByLogisticsCoordinator(logistics);
        return ResponseEntity.ok(ApiResponse.success("My tasks fetched", deliveries));
    }
    
    @GetMapping("/track/{trackingId}")
    public ResponseEntity<?> trackDelivery(@PathVariable String trackingId) {
        Delivery delivery = deliveryRepository.findByTrackingId(trackingId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));
        return ResponseEntity.ok(ApiResponse.success("Tracking info", delivery));
    }
}