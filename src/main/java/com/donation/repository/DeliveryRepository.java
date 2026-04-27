package com.donation.repository;

import com.donation.model.Delivery;
import com.donation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByStatus(String status);
    List<Delivery> findByLogisticsCoordinator(User logisticsCoordinator);
    Optional<Delivery> findByTrackingId(String trackingId);
}