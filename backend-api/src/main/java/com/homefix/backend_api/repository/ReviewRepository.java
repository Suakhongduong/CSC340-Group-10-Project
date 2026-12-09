package com.homefix.backend_api.repository;

import com.homefix.backend_api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

// This repository handles our review database operations.
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Check whether an appointment already has a review.
    boolean existsByAppointment_AppointmentId(Long appointmentId);

}
