package com.balarama.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.dto.response.BannerResponse;
import com.balarama.app.dto.response.DashboardSummaryResponse;
import com.balarama.app.dto.response.DroneBookingResponse;
import com.balarama.app.dto.response.PagedResponse;
import com.balarama.app.service.implementation.DashboardService;
import com.balarama.app.service.implementation.UserDetailsImpl;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getSummary(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSummary(currentUser.getId())));
    }

    @GetMapping("/my-bookings")
    public ResponseEntity<ApiResponse<PagedResponse<DroneBookingResponse>>> getMyBookings(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                dashboardService.getMyBookings(currentUser.getId(), page, size)));
    }

    @GetMapping("/banner")
    public ResponseEntity<ApiResponse<List<BannerResponse>>> getBanners() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getBanners()));
    }
}
