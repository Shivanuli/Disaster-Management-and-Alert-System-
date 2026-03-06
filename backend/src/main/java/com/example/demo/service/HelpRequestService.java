package com.example.demo.service;

import com.example.demo.Entity.HelpRequest;
import com.example.demo.Entity.User;
import com.example.demo.repository.HelpRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HelpRequestService {

    private final HelpRequestRepository helpRequestRepository;
    private final UserService userService;

    public HelpRequestService(HelpRequestRepository helpRequestRepository, UserService userService) {
        this.helpRequestRepository = helpRequestRepository;
        this.userService = userService;
    }

    public HelpRequest createRequest(HelpRequest request, String citizenEmail) {
        User citizen = userService.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        request.setCitizen(citizen);
        request.setCreatedAt(LocalDateTime.now());
        request.setStatus("PENDING");
        return helpRequestRepository.save(request);
    }

    public List<HelpRequest> getAllRequests() {
        return helpRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<HelpRequest> getRequestsByCitizen(String email) {
        User citizen = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return helpRequestRepository.findByCitizen(citizen);
    }

    public HelpRequest assignResponder(Long requestId, String responderEmail) {
        HelpRequest request = helpRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        User responder = userService.findByEmail(responderEmail)
                .orElseThrow(() -> new RuntimeException("Responder not found"));

        request.setAssignedResponder(responder);
        request.setStatus("ASSIGNED");
        return helpRequestRepository.save(request);
    }

    public HelpRequest resolveRequest(Long requestId) {
        HelpRequest request = helpRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus("RESOLVED");
        request.setResolvedAt(LocalDateTime.now());
        return helpRequestRepository.save(request);
    }

    public List<HelpRequest> getRequestsByResponder(String email) {
        User responder = userService.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return helpRequestRepository.findByAssignedResponder(responder);
    }
}
