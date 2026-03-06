package com.example.demo.repository;

import com.example.demo.Entity.HelpRequest;
import com.example.demo.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HelpRequestRepository extends JpaRepository<HelpRequest, Long> {
    List<HelpRequest> findByCitizen(User citizen);

    List<HelpRequest> findByAssignedResponder(User responder);

    List<HelpRequest> findByStatus(String status);

    List<HelpRequest> findAllByOrderByCreatedAtDesc();
}
