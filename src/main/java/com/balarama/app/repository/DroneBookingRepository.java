package com.balarama.app.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.balarama.app.model.DroneBooking;

public interface DroneBookingRepository extends JpaRepository<DroneBooking, Long> {
    Optional<DroneBooking> findByBookingReference(String bookingReference);

    boolean existsByBookingReference(String bookingReference);

    Page<DroneBooking> findByBookingDate(LocalDate bookingDate, Pageable pageable);

    Page<DroneBooking> findByPincode(String pincode, Pageable pageable);

    Page<DroneBooking> findByBookingDateAndPincode(LocalDate bookingDate, String pincode, Pageable pageable);
}
