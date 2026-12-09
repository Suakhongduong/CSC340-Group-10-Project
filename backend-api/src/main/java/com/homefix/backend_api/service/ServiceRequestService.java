package com.homefix.backend_api.service;

import com.homefix.backend_api.entity.Customer;
import com.homefix.backend_api.entity.ServiceRequest;
import com.homefix.backend_api.repository.CustomerRepository;
import com.homefix.backend_api.repository.ServiceRequestRepository;
import com.homefix.backend_api.entity.Provider;
import com.homefix.backend_api.repository.ProviderRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class ServiceRequestService {

    // These repositories help us communicate with the database
    private final ServiceRequestRepository requestRepository;
    private final CustomerRepository customerRepository;
    private final ProviderRepository providerRepository;

    // Spring automatically connects our repositories
    public ServiceRequestService(
            ServiceRequestRepository requestRepository,
            CustomerRepository customerRepository,
            ProviderRepository providerRepository) {

        this.requestRepository = requestRepository;
        this.customerRepository = customerRepository;
        this.providerRepository = providerRepository;
    }

    // Get every service request
    public List<ServiceRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    // Find one service request using its ID
    public Optional<ServiceRequest> getRequestById(Long id) {
        return requestRepository.findById(id);
    }

    // Let a customer request a quote from a provider.
    public Optional<ServiceRequest> createRequest(
            Long customerId, ServiceRequest request) {

        // Check if the customer exists.
        Optional<Customer> customer = customerRepository.findById(customerId);

        if (customer.isEmpty()) {
            return Optional.empty();
        }

        // Check if a provider was selected.
        if (request.getProvider() == null ||
                request.getProvider().getId() == null) {

            return Optional.empty();
        }

        // Check if the provider exists.
        Optional<Provider> provider = providerRepository.findById(
                request.getProvider().getId());

        if (provider.isEmpty()) {
            return Optional.empty();
        }

        // Validate the selected service.
        if (provider.get().getServiceType() == null ||
                !provider.get().getServiceType().equals(
                        request.getServiceType())) {

            throw new IllegalArgumentException(
                    "Invalid service for the selected provider.");
        }

        // Validate the service address.
        if (request.getAddress() == null ||
                request.getAddress().isBlank()) {

            throw new IllegalArgumentException(
                    "Service address is required.");
        }

        // Connect the customer and provider.
        request.setCustomer(customer.get());
        request.setProvider(provider.get());

        // Let PostgreSQL generate the ID.
        request.setRequestId(null);

        // New quote requests start as pending.
        request.setStatus("PENDING");

        // Prices have not been determined yet.
        request.setEstimatedPrice(null);
        request.setFinalPrice(null);
        request.setCreatedAt(null);
        request.setProposedTimeOne(null);
        request.setProposedTimeTwo(null);

        // Save the request to Neon.
        return Optional.of(requestRepository.save(request));
    }

    // Delete a service request
    public boolean deleteRequest(Long id) {

        // Make sure the request exists before deleting
        if (!requestRepository.existsById(id)) {
            return false;
        }

        // Remove the request from the database
        requestRepository.deleteById(id);
        return true;
    }

    // Update a service request
    public Optional<ServiceRequest> updateRequest(
            Long id, ServiceRequest updatedRequest) {

        Optional<ServiceRequest> existing = requestRepository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        ServiceRequest request = existing.get();

        if (updatedRequest.getDescription() != null) {
            request.setDescription(updatedRequest.getDescription());
        }

        if (updatedRequest.getAddress() != null) {
            request.setAddress(updatedRequest.getAddress());
        }

        if (updatedRequest.getNotes() != null) {
            request.setNotes(updatedRequest.getNotes());
        }

        return Optional.of(requestRepository.save(request));
    }

    // Allow a provider to submit a quote and appointment options.
    public Optional<ServiceRequest> submitQuote(
            Long requestId,
            Long providerId,
            BigDecimal price,
            LocalDateTime proposedTimeOne,
            LocalDateTime proposedTimeTwo) {

        Optional<ServiceRequest> existing = requestRepository.findById(requestId);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        ServiceRequest request = existing.get();

        // Make sure the request belongs to this provider.
        if (request.getProvider() == null ||
                !request.getProvider().getId().equals(providerId)) {

            throw new IllegalArgumentException(
                    "This request does not belong to this provider.");
        }

        // Validate the price.
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Quote price must be greater than zero.");
        }

        // Validate the request status.
        if (!"PENDING".equals(request.getStatus()) &&
                !"QUOTED".equals(request.getStatus())) {

            throw new IllegalArgumentException(
                    "This request cannot receive a quote.");
        }

        // Make sure both appointment options are provided.
        if (proposedTimeOne == null || proposedTimeTwo == null) {

            throw new IllegalArgumentException(
                    "Please provide two appointment options.");
        }

        // Both appointment times must be in the future.
        LocalDateTime now = LocalDateTime.now();

        if (!proposedTimeOne.isAfter(now) ||
                !proposedTimeTwo.isAfter(now)) {

            throw new IllegalArgumentException(
                    "Appointment times must be in the future.");
        }

        // The two options must be different.
        if (proposedTimeOne.equals(proposedTimeTwo)) {

            throw new IllegalArgumentException(
                    "Please provide two different appointment times.");
        }

        // Save the quote and appointment options.
        request.setEstimatedPrice(price);
        request.setProposedTimeOne(proposedTimeOne);
        request.setProposedTimeTwo(proposedTimeTwo);
        request.setStatus("QUOTED");

        return Optional.of(requestRepository.save(request));
    }

    // Cancel a request without deleting it
    public Optional<ServiceRequest> cancelRequest(Long id) {

        Optional<ServiceRequest> existing = requestRepository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        ServiceRequest request = existing.get();
        request.setStatus("CANCELLED");

        return Optional.of(requestRepository.save(request));
    }

}
