package com.homefix.backend_api.controller;

import com.homefix.backend_api.entity.Appointment;
import com.homefix.backend_api.service.AppointmentService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentService appointmentService;

    // Connect the controller to the service
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Get all appointments
    @GetMapping("/appointments")
    public List<Appointment> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    // Get one appointment by ID
    @GetMapping("/appointments/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Schedule an appointment for a service request
    @PostMapping("/service-requests/{requestId}/appointments")
    public ResponseEntity<Appointment> createAppointment(
            @PathVariable Long requestId,
            @Valid @RequestBody Appointment appointment) {

        return appointmentService.createAppointment(requestId, appointment)
                .map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Accept a quote and schedule an appointment
    @PostMapping("/customers/{customerId}/service-requests/{requestId}/accept")
    public ResponseEntity<?> acceptQuote(
            @PathVariable Long customerId,
            @PathVariable Long requestId,
            @RequestBody Map<String, String> body) {

        try {

            String time = body.get("selectedTime");

            if (time == null || time.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message",
                                "Please select an appointment time."));
            }

            LocalDateTime selectedTime = LocalDateTime.parse(time);

            var saved = appointmentService.acceptQuoteAndSchedule(
                    customerId,
                    requestId,
                    selectedTime);

            if (saved.isEmpty()) {
                return ResponseEntity.status(404)
                        .body(Map.of("message",
                                "Service request not found."));
            }

            return ResponseEntity.status(201).body(saved.get());

        } catch (DateTimeParseException error) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid appointment time."));

        } catch (IllegalArgumentException error) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", error.getMessage()));
        }
    }

    // Delete an appointment
    @DeleteMapping("/appointments/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {

        if (appointmentService.deleteAppointment(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // Reschedule an appointment
    @PutMapping("/appointments/{id}")
    public ResponseEntity<Appointment> rescheduleAppointment(
            @PathVariable Long id,
            @RequestBody Appointment updatedAppointment) {

        return appointmentService
                .rescheduleAppointment(id, updatedAppointment)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Cancel an appointment
    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<Appointment> cancelAppointment(
            @PathVariable Long id) {

        return appointmentService.cancelAppointment(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get all appointments belonging to a customer
    @GetMapping("/customers/{customerId}/appointments")
    public List<Appointment> getAppointmentsByCustomer(
            @PathVariable Long customerId) {

        return appointmentService.getAppointmentsByCustomer(customerId);
    }

}
