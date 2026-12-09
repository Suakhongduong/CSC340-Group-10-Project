package com.homefix.backend_api.controller;

import com.homefix.backend_api.entity.ServiceRequest;
import com.homefix.backend_api.service.ServiceRequestService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api")
public class ServiceRequestController {

    // Connect our controller to the service layer
    private final ServiceRequestService requestService;

    // Spring automatically provides the service
    public ServiceRequestController(ServiceRequestService requestService) {
        this.requestService = requestService;
    }

    // Retrieve requests assigned to a specific provider.
    @GetMapping("/providers/{providerId}/service-requests")
    public List<ServiceRequest> getRequestsByProvider(
            @PathVariable Long providerId) {

        return requestService.getAllRequests()
                .stream()
                .filter(request -> request.getProvider() != null &&
                        request.getProvider().getId().equals(providerId))
                .toList();
    }

    // Retrieve service requests belonging to a customer.
    @GetMapping("/customers/{customerId}/service-requests")
    public List<ServiceRequest> getRequestsByCustomer(
            @PathVariable Long customerId) {

        return requestService.getAllRequests()
                .stream()
                .filter(request -> request.getCustomer() != null &&
                        request.getCustomer().getCustomerId().equals(customerId))
                .toList();
    }

    // Get all service requests
    @GetMapping("/service-requests")
    public List<ServiceRequest> getAllRequests() {
        return requestService.getAllRequests();
    }

    // Find a specific request using its ID
    @GetMapping("/service-requests/{id}")
    public ResponseEntity<ServiceRequest> getRequestById(@PathVariable Long id) {

        // Return 200 if found, otherwise 404
        return requestService.getRequestById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Let a customer submit a quote request.
    @PostMapping("/customers/{customerId}/service-requests")
    public ResponseEntity<?> createRequest(
            @PathVariable Long customerId,
            @Valid @RequestBody ServiceRequest request) {

        try {

            if (request.getProvider() == null ||
                    request.getProvider().getId() == null) {

                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Please select a provider."));
            }

            var saved = requestService.createRequest(customerId, request);

            if (saved.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "Customer or provider not found."));
            }

            return ResponseEntity.status(201).body(saved.get());

        } catch (IllegalArgumentException error) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", error.getMessage()));
        }
    }

    // Delete a service request
    @DeleteMapping("/service-requests/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Long id) {

        // Return 204 if deleted, otherwise 404
        if (requestService.deleteRequest(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // Update a service request
    @PutMapping("/service-requests/{id}")
    public ResponseEntity<ServiceRequest> updateRequest(
            @PathVariable Long id,
            @RequestBody ServiceRequest updatedRequest) {

        return requestService.updateRequest(id, updatedRequest)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Allow a provider to submit a quote and appointment options.
    @PutMapping("/providers/{providerId}/service-requests/{requestId}/quote")
    public ResponseEntity<?> submitQuote(
            @PathVariable Long providerId,
            @PathVariable Long requestId,
            @RequestBody ServiceRequest quote) {

        try {

            var saved = requestService.submitQuote(
                    requestId,
                    providerId,
                    quote.getEstimatedPrice(),
                    quote.getProposedTimeOne(),
                    quote.getProposedTimeTwo());

            if (saved.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("message", "Service request not found."));
            }

            return ResponseEntity.ok(saved.get());

        } catch (IllegalArgumentException error) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", error.getMessage()));
        }
    }

    // Cancel a service request
    @PutMapping("/service-requests/{id}/cancel")
    public ResponseEntity<ServiceRequest> cancelRequest(
            @PathVariable Long id) {

        return requestService.cancelRequest(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
