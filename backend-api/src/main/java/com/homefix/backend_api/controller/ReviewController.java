package com.homefix.backend_api.controller;

import com.homefix.backend_api.entity.Review;
import com.homefix.backend_api.service.ReviewService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Optional;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    // This connects our controller to the review service
    private final ReviewService reviewService;

    // Spring automatically gives us the service
    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Get every review saved in the database
    @GetMapping("/reviews")
    public List<Review> getAllReviews() {
        return reviewService.getAllReviews();
    }

    // Find one review using its ID
    @GetMapping("/reviews/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long id) {

        // Return 200 if we find it, or 404 if it doesn't exist
        return reviewService.getReviewById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Require customers to review completed appointments.
    @PostMapping("/customers/{customerId}/reviews")
    public ResponseEntity<?> createReview(
            @PathVariable Long customerId,
            @RequestBody Review review) {

        return ResponseEntity.badRequest().body(
                Map.of("message",
                        "Please submit a review through a completed appointment."));
    }

    // Submit a review for a completed appointment.
    @PostMapping("/customers/{customerId}/appointments/{appointmentId}/reviews")
    public ResponseEntity<?> createAppointmentReview(
            @PathVariable Long customerId,
            @PathVariable Long appointmentId,
            @RequestBody Review review) {

        try {

            Optional<Review> saved = reviewService.createAppointmentReview(
                    customerId, appointmentId, review);

            if (saved.isEmpty()) {
                return ResponseEntity.status(404).body(
                        Map.of("message", "Appointment not found."));
            }

            return ResponseEntity.status(201).body(saved.get());

        } catch (IllegalArgumentException error) {

            return ResponseEntity.badRequest().body(
                    Map.of("message", error.getMessage()));

        } catch (DataIntegrityViolationException error) {

            return ResponseEntity.status(409).body(
                    Map.of("message", "Review could not be saved. It may already exist."));
        }
    }

    // Delete a review using its ID
    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {

        // Return 204 when deleted, or 404 if it wasn't found
        if (reviewService.deleteReview(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    // Update an existing review
    @PutMapping("/reviews/{id}")
    public ResponseEntity<Review> updateReview(
            @PathVariable Long id,
            @RequestBody Review updatedReview) {

        return reviewService.updateReview(id, updatedReview)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

}
