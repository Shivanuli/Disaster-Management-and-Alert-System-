package com.example.demo.controller;

import com.example.demo.Entity.HelpRequest;
import com.example.demo.service.HelpRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/help-requests")
public class HelpRequestController {

    private final HelpRequestService helpRequestService;

    public HelpRequestController(HelpRequestService helpRequestService) {
        this.helpRequestService = helpRequestService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<HelpRequest> createRequest(@RequestBody HelpRequest request, Authentication authentication) {
        return ResponseEntity.ok(helpRequestService.createRequest(request, authentication.getName()));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<List<HelpRequest>> getMyRequests(Authentication authentication) {
        return ResponseEntity.ok(helpRequestService.getRequestsByCitizen(authentication.getName()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<HelpRequest>> getAllRequests() {
        return ResponseEntity.ok(helpRequestService.getAllRequests());
    }

    @PutMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HelpRequest> assignResponder(@PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        String email = payload.get("responderEmail");
        return ResponseEntity.ok(helpRequestService.assignResponder(id, email));
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESPONDER')")
    public ResponseEntity<HelpRequest> resolveRequest(@PathVariable Long id) {
        return ResponseEntity.ok(helpRequestService.resolveRequest(id));
    }

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('RESPONDER')")
    public ResponseEntity<List<HelpRequest>> getAssignedRequests(Authentication authentication) {
        return ResponseEntity.ok(helpRequestService.getRequestsByResponder(authentication.getName()));
    }
}
