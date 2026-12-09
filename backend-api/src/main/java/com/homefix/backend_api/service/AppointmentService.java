package com.homefix.backend_api.service;

import com.homefix.backend_api.entity.Appointment;
import com.homefix.backend_api.entity.ServiceRequest;
import com.homefix.backend_api.repository.AppointmentRepository;
import com.homefix.backend_api.repository.ServiceRequestRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ServiceRequestRepository requestRepository;

    // Connect the repositories
    public AppointmentService(
            AppointmentRepository appointmentRepository,
            ServiceRequestRepository requestRepository) {

        this.appointmentRepository = appointmentRepository;
        this.requestRepository = requestRepository;
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Find one appointment by ID
    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }

    // Schedule an appointment for an existing service request
    public Optional<Appointment> createAppointment(
            Long requestId, Appointment appointment) {

        // Check which request ID was sent
        System.out.println("Creating appointment for request: " + requestId);

        // Find the service request
        Optional<ServiceRequest> request = requestRepository.findById(requestId);

        // Check whether the request exists
        System.out.println("Service request found: " + request.isPresent());

        if (request.isEmpty()) {
            return Optional.empty();
        }

        // Connect the appointment to the service request
        appointment.setServiceRequest(request.get());

        // Let PostgreSQL generate the ID
        appointment.setAppointmentId(null);

        // New appointments start as scheduled
        appointment.setStatus("SCHEDULED");

        // Save the appointment to Neon
        Appointment savedAppointment = appointmentRepository.save(appointment);

        System.out.println("Appointment created: "
                + savedAppointment.getAppointmentId());

        return Optional.of(savedAppointment);
    }

    // Accept a quote and schedule an appointment
    @Transactional
    public Optional<Appointment> acceptQuoteAndSchedule(
            Long customerId,
            Long requestId,
            LocalDateTime selectedTime) {

        Optional<ServiceRequest> existing = requestRepository.findById(requestId);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        ServiceRequest request = existing.get();

        // Verify that the request belongs to the customer
        if (!request.getCustomer().getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException(
                    "This quote does not belong to you.");
        }

        // Only quoted requests can be accepted
        if (!"QUOTED".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "This quote cannot be accepted.");
        }

        // Make sure a provider and price exist
        if (request.getProvider() == null ||
                request.getEstimatedPrice() == null ||
                request.getEstimatedPrice().signum() <= 0) {
            throw new IllegalArgumentException(
                    "This quote is incomplete.");
        }

        // Validate the selected appointment time
        if (selectedTime == null ||
                !selectedTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Please select a future appointment time.");
        }

        // Verify that the provider offered this time
        if (!selectedTime.equals(request.getProposedTimeOne()) &&
                !selectedTime.equals(request.getProposedTimeTwo())) {
            throw new IllegalArgumentException(
                    "Please select one of the offered appointment times.");
        }

        // Appointments last one hour for the prototype
        LocalDateTime endTime = selectedTime.plusHours(1);

        // Check existing appointments
        for (Appointment booked : appointmentRepository.findAll()) {

            if ("CANCELLED".equals(booked.getStatus())) {
                continue;
            }

            ServiceRequest bookedRequest = booked.getServiceRequest();

            // Prevent duplicate appointments
            if (bookedRequest.getRequestId().equals(requestId)) {
                throw new IllegalArgumentException(
                        "An appointment already exists for this request.");
            }

            // Check appointments belonging to the same provider
            if (bookedRequest.getProvider() != null &&
                    bookedRequest.getProvider().getId()
                            .equals(request.getProvider().getId())) {

                LocalDateTime bookedStart = booked.getStartTime();

                if (bookedStart == null) {
                    bookedStart = booked.getAppointmentDate();
                }

                if (bookedStart == null) {
                    continue;
                }

                LocalDateTime bookedEnd = booked.getEndTime();

                if (bookedEnd == null) {
                    bookedEnd = bookedStart.plusHours(1);
                }

                // Check whether appointment times overlap
                if (selectedTime.isBefore(bookedEnd) &&
                        endTime.isAfter(bookedStart)) {

                    throw new IllegalArgumentException(
                            "This appointment time is no longer available.");
                }
            }
        }

        // Create the appointment
        Appointment appointment = new Appointment();

        appointment.setServiceRequest(request);
        appointment.setAppointmentDate(selectedTime);
        appointment.setStartTime(selectedTime);
        appointment.setEndTime(endTime);
        appointment.setAddress(request.getAddress());
        appointment.setStatus("SCHEDULED");

        // Update the quote status
        request.setStatus("ACCEPTED");
        requestRepository.save(request);

        // Save the appointment to Neon
        return Optional.of(appointmentRepository.save(appointment));
    }

    // Delete an appointment
    public boolean deleteAppointment(Long id) {

        // Check whether the appointment exists
        if (!appointmentRepository.existsById(id)) {
            return false;
        }

        // Delete the appointment
        appointmentRepository.deleteById(id);
        return true;
    }

    // Reschedule an existing appointment
    public Optional<Appointment> rescheduleAppointment(
            Long id, Appointment updatedAppointment) {

        Optional<Appointment> existing = appointmentRepository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = existing.get();

        // Update the appointment date
        if (updatedAppointment.getAppointmentDate() != null) {
            appointment.setAppointmentDate(
                    updatedAppointment.getAppointmentDate());
        }

        // Update the start time
        if (updatedAppointment.getStartTime() != null) {
            appointment.setStartTime(
                    updatedAppointment.getStartTime());
        }

        // Update the end time
        if (updatedAppointment.getEndTime() != null) {
            appointment.setEndTime(
                    updatedAppointment.getEndTime());
        }

        appointment.setStatus("SCHEDULED");

        return Optional.of(appointmentRepository.save(appointment));
    }

    // Cancel an appointment without deleting it
    public Optional<Appointment> cancelAppointment(Long id) {

        Optional<Appointment> existing = appointmentRepository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = existing.get();
        appointment.setStatus("CANCELLED");

        return Optional.of(appointmentRepository.save(appointment));
    }

    // Get appointments belonging to a customer
    public List<Appointment> getAppointmentsByCustomer(Long customerId) {

        return appointmentRepository
                .findByServiceRequest_Customer_CustomerId(customerId);
    }

}
