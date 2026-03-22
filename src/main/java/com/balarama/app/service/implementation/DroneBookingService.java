package com.balarama.app.service.implementation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.balarama.app.dto.request.DroneBookingRequest;
import com.balarama.app.dto.response.DroneBookingResponse;
import com.balarama.app.dto.response.PagedResponse;
import com.balarama.app.model.DroneBooking;
import com.balarama.app.model.enums.SprayAreaUnit;
import com.balarama.app.repository.DroneBookingRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DroneBookingService {
    private static final double SQUARE_FEET_PER_ACRE = 43560d;
    private final DroneBookingRepository repository;

    @Transactional
    public DroneBookingResponse create(DroneBookingRequest request) {
        DroneBooking booking = new DroneBooking();
        booking.setBookingReference(generateUniqueReference());
        applyRequest(booking, request);
        return toResponse(repository.save(booking));
    }

    @Transactional(readOnly = true)
    public DroneBookingResponse findByReference(String bookingReference) {
        return toResponse(getByReference(bookingReference));
    }

    @Transactional(readOnly = true)
    public PagedResponse<DroneBookingResponse> list(LocalDate bookingDate, String pincode, int page, int size) {
        String normalizedPincode = normalizePincode(pincode);
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(1, Math.min(size, 200));
        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by("bookingDate").ascending().and(Sort.by("startTime").ascending()));
        Page<DroneBooking> bookings;
        if (bookingDate != null && normalizedPincode != null) {
            bookings = repository.findByBookingDateAndPincode(bookingDate, normalizedPincode, pageable);
        } else if (bookingDate != null) {
            bookings = repository.findByBookingDate(bookingDate, pageable);
        } else if (normalizedPincode != null) {
            bookings = repository.findByPincode(normalizedPincode, pageable);
        } else {
            bookings = repository.findAll(pageable);
        }
        List<DroneBookingResponse> content = bookings.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return PagedResponse.from(bookings, content);
    }

    @Transactional
    public DroneBookingResponse update(DroneBookingRequest request) {
        String bookingReference = request.getBookingReference();
        if (bookingReference == null || bookingReference.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking reference must be provided for updates");
        }
        DroneBooking booking = getByReference(bookingReference);
        applyRequest(booking, request);
        return toResponse(repository.save(booking));
    }

    @Transactional
    public void delete(String bookingReference) {
        DroneBooking booking = getByReference(bookingReference);
        booking.setActive(Boolean.FALSE);
        repository.save(booking);
    }

    private DroneBooking getByReference(String bookingReference) {
        String normalizedReference = bookingReference == null ? null : bookingReference.trim();
        if (normalizedReference == null || normalizedReference.isEmpty()) {
            throw new IllegalArgumentException("Booking reference must be provided");
        }
        return repository.findByBookingReference(normalizedReference)
                .orElseThrow(() -> new IllegalArgumentException("Drone booking not found for reference: " + normalizedReference));
    }

    private void applyRequest(DroneBooking booking, DroneBookingRequest request) {
        booking.setBookingDate(request.getBookingDate());
        booking.setStartTime(request.getStartTime());
        booking.setDurationMinutes(request.getDurationMinutes());
        booking.setPincode(request.getPincode().trim());
        booking.setSprayAreaInAcres(convertToAcres(request.getSprayArea(), request.getSprayAreaUnit()));
        booking.setAreaUnit(request.getSprayAreaUnit());
        booking.setNotes(request.getNotes());
        booking.setActive(Boolean.TRUE);
    }

    private DroneBookingResponse toResponse(DroneBooking booking) {
        LocalTime endTime = booking.getStartTime().plusMinutes(booking.getDurationMinutes());
        Double sprayAreaInAcres = booking.getSprayAreaInAcres();
        Double sprayAreaInSquareFeet = sprayAreaInAcres == null ? null : sprayAreaInAcres * SQUARE_FEET_PER_ACRE;
        return DroneBookingResponse.builder()
                .bookingReference(booking.getBookingReference())
                .bookingDate(booking.getBookingDate())
                .startTime(booking.getStartTime())
                .endTime(endTime)
                .durationMinutes(booking.getDurationMinutes())
                .pincode(booking.getPincode())
                .sprayAreaInAcres(sprayAreaInAcres)
                .sprayAreaInSquareFeet(sprayAreaInSquareFeet)
                .sprayAreaUnit(booking.getAreaUnit())
                .notes(booking.getNotes())
                .active(booking.getActive())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }

    private double convertToAcres(Double sprayArea, SprayAreaUnit unit) {
        if (sprayArea == null || sprayArea <= 0) {
            throw new IllegalArgumentException("Spray area must be greater than zero");
        }
        if (unit == null) {
            throw new IllegalArgumentException("Spray area unit must be provided");
        }
        return unit == SprayAreaUnit.SQUARE_FEET ? sprayArea / SQUARE_FEET_PER_ACRE : sprayArea;
    }

    private String normalizePincode(String pincode) {
        if (pincode == null) {
            return null;
        }
        String trimmed = pincode.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String generateUniqueReference() {
        String reference;
        do {
            reference = "DRN-" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 10).toUpperCase();
        } while (repository.existsByBookingReference(reference));
        return reference;
    }
}
