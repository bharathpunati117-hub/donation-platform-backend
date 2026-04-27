package com.donation.repository;

import com.donation.model.Request;
import com.donation.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {
    List<Request> findByRecipient(User recipient);
    List<Request> findByStatus(String status);
    List<Request> findByUrgency(String urgency);
}