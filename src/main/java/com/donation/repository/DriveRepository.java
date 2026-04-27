package com.donation.repository;

import com.donation.model.Drive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DriveRepository extends JpaRepository<Drive, Long> {
    List<Drive> findByStatus(String status);
    
    @Query("SELECT d FROM Drive d WHERE d.startDate <= CURRENT_TIMESTAMP AND d.endDate >= CURRENT_TIMESTAMP")
    List<Drive> findActiveDrives();
    
    @Query("SELECT COALESCE(SUM(d.collectedItems), 0) FROM Drive d")
    Integer getTotalCollectedItems();
    
    @Query("SELECT COALESCE(SUM(d.targetItems), 0) FROM Drive d")
    Integer getTotalTargetItems();
}