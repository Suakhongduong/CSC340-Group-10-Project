package com.homefix.backend_api.service;

import com.homefix.backend_api.entity.Customer;
import com.homefix.backend_api.entity.Review;
import com.homefix.backend_api.repository.AppointmentRepository;
import com.homefix.backend_api.repository.CustomerRepository;
import com.homefix.backend_api.repository.ReviewRepository;
import com.homefix.backend_api.entity.Provider;
import com.homefix.backend_api.repository.ProviderRepository;
import com.homefix.backend_api.entity.Appointment;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    // These repositories help us work with the database
    private final ReviewRepository reviewRepository;
    private final CustomerRepository customerRepository;
    private final ProviderRepository providerRepository;
    private final AppointmentRepository appointmentRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            CustomerRepository customerRepository,
            ProviderRepository providerRepository,
            AppointmentRepository appointmentRepository) {

        this.reviewRepository = reviewRepository;
        this.customerRepository = customerRepository;
        this.providerRepository = providerRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Get every review in the database
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    // Find a specific review using its ID
    public Optional<Review> getReviewById(Long id) {
        return reviewRepository.findById(id);
    }

    // Create a review for an existing customer
    public Optional<Review> createReview(Long customerId, Review review) {

        // First, check if the customer actually exists
        Optional<Customer> customer = customerRepository.findById(customerId);

        if (customer.isEmpty()) {
            // No customer found, so we can't save their review
            return Optional.empty();
        }

        // Connect this review to the customer
        review.setCustomer(customer.get());
        // Make sure a valid provider was selected.
        if (review.getProvider() == null ||
                review.getProvider().getId() == null) {
            return Optional.empty();
        }

        Optional<Provider> provider = providerRepository.findById(review.getProvider().getId());

        if (provider.isEmpty()) {
            return Optional.empty();
        }

        // Connect the review to the existing provider.
        review.setProvider(provider.get());

        // Let PostgreSQL generate a new review ID
        review.setReviewId(null);

        // Save the review and return it
        return Optional.of(reviewRepository.save(review));
    }

    // Create a review for a completed appointment.
    public Optional<Review> createAppointmentReview(
            Long customerId, Long appointmentId, Review review) {

        // Find the appointment.
        Optional<Appointment> existing = appointmentRepository.findById(appointmentId);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Appointment appointment = existing.get();

        // Make sure the appointment belongs to this customer.
        if (!appointment.getServiceRequest().getCustomer()
                .getCustomerId().equals(customerId)) {

            throw new IllegalArgumentException(
                    "This appointment does not belong to you.");
        }

        // Only completed appointments can receive reviews.
        if (!"COMPLETED".equals(appointment.getStatus())) {

            throw new IllegalArgumentException(
                    "You can only review completed services.");
        }

        // Prevent duplicate reviews.
        if (reviewRepository.existsByAppointment_AppointmentId(
                appointmentId)) {

            throw new IllegalArgumentException(
                    "You have already reviewed this appointment.");
        }

        // Validate the rating.
        if (review.getRating() < 1 || review.getRating() > 5) {

            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
        }

        // Validate the written review.
        if (review.getComment() == null ||
                review.getComment().isBlank()) {

            throw new IllegalArgumentException(
                    "Please write a review.");
        }

        // Retrieve the provider from the service request.
        Provider provider = appointment.getServiceRequest().getProvider();

        if (provider == null) {

            throw new IllegalArgumentException(
                    "No provider is associated with this appointment.");
        }

        // Connect the review to the correct records.
        review.setCustomer(
                appointment.getServiceRequest().getCustomer());

        review.setProvider(provider);
        review.setAppointment(appointment);
        review.setReviewId(null);
        review.setCreatedAt(null);

        // Save the review to Neon.
        return Optional.of(reviewRepository.save(review));
    }

    // Delete a review if it exists
    public boolean deleteReview(Long id) {

        // Check before trying to delete anything
        if (!reviewRepository.existsById(id)) {
            return false;
        }

        // Remove the review from the database
        reviewRepository.deleteById(id);
        return true;
    }

    // Update a review
    public Optional<Review> updateReview(
            Long id, Review updatedReview) {

        Optional<Review> existing = reviewRepository.findById(id);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Review review = existing.get();

        if (updatedReview.getRating() >= 1
                && updatedReview.getRating() <= 5) {
            review.setRating(updatedReview.getRating());
        }

        if (updatedReview.getComment() != null) {
            review.setComment(updatedReview.getComment());
        }

        return Optional.of(reviewRepository.save(review));
    }

}
