package com.balarama.app.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.balarama.app.dto.request.DroneBookingRequest;
import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.dto.response.DroneBookingResponse;
import com.balarama.app.dto.response.PagedResponse;
import com.balarama.app.service.implementation.DroneBookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DroneBookingController {

    private final DroneBookingService service;

    @PostMapping("/drone-booking")
    public ResponseEntity<ApiResponse<DroneBookingResponse>> create(@Valid @RequestBody DroneBookingRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.create(request)));
    }

    @GetMapping("/drone-bookings")
    public ResponseEntity<ApiResponse<PagedResponse<DroneBookingResponse>>> list(
            @RequestParam(value = "bookingDate", required = false)
            @DateTimeFormat(pattern = "dd-MM-yyyy")
            LocalDate bookingDate,
            @RequestParam(value = "pincode", required = false) String pincode,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(service.list(bookingDate, pincode, page, size)));
    }

    @GetMapping("/drone-booking/by-reference")
    public ResponseEntity<ApiResponse<DroneBookingResponse>> findByReference(
            @RequestParam("bookingReference") String bookingReference) {
        return ResponseEntity.ok(ApiResponse.success(service.findByReference(bookingReference)));
    }

    @PutMapping("/drone-booking")
    public ResponseEntity<ApiResponse<DroneBookingResponse>> update(@Valid @RequestBody DroneBookingRequest request) {
        return ResponseEntity.ok(ApiResponse.success(service.update(request)));
    }

    @DeleteMapping("/drone-booking")
    public ResponseEntity<ApiResponse<Void>> delete(
            @RequestParam("bookingReference") String bookingReference) {
        service.delete(bookingReference);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
