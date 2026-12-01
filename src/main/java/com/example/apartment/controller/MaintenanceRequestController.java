package com.example.apartment.controller;

import com.example.apartment.dto.*;
import com.example.apartment.model.Category;
import com.example.apartment.model.Status;
import com.example.apartment.service.MaintenanceRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class MaintenanceRequestController {

    private final MaintenanceRequestService requestService;

    public MaintenanceRequestController(MaintenanceRequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<MaintenanceRequestResponse> createRequest(@Valid @RequestBody CreateMaintenanceRequest request) {
        MaintenanceRequestResponse created = requestService.createRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<MaintenanceRequestResponse>> getAllRequests(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Long residentId) {
        return ResponseEntity.ok(requestService.getAllRequests(status, category, residentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaintenanceRequestResponse> getRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.getRequestById(id));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<RequestUpdateResponse>> getRequestHistory(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.getRequestHistory(id));
    }

    @PutMapping("/{id}/assign/{staffId}")
    public ResponseEntity<MaintenanceRequestResponse> assignStaff(@PathVariable Long id,
                                                                 @PathVariable Long staffId) {
        return ResponseEntity.ok(requestService.assignStaff(id, staffId));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<MaintenanceRequestResponse> updateStatus(@PathVariable Long id,
                                                                   @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(requestService.updateStatus(id, request));
    }

    @PostMapping("/{id}/feedback")
    public ResponseEntity<MaintenanceRequestResponse> submitFeedback(@PathVariable Long id,
                                                                     @Valid @RequestBody FeedbackRequest request) {
        return ResponseEntity.ok(requestService.submitFeedback(id, request));
    }
}
