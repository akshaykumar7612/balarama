package com.balarama.app.service.implementation;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.balarama.app.dto.response.BannerResponse;
import com.balarama.app.dto.response.DashboardSummaryResponse;
import com.balarama.app.dto.response.DroneBookingResponse;
import com.balarama.app.dto.response.PagedResponse;
import com.balarama.app.model.MachineRegistry;
import com.balarama.app.repository.DroneBookingRepository;
import com.balarama.app.repository.MachineRegistryRepository;
import com.balarama.app.repository.MachineServiceAreaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DroneBookingRepository bookingRepository;
    private final MachineRegistryRepository machineRepository;
    private final MachineServiceAreaRepository serviceAreaRepository;
    private final DroneBookingService droneBookingService;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(Long userId) {
        long totalMachines = machineRepository.countBySeller_Id(userId);
        long totalBookings = bookingRepository.count();
        long activeBookings = bookingRepository.countByActiveTrue();
        double totalEarnings = bookingRepository.calculateTotalEarnings();

        return new DashboardSummaryResponse(totalBookings, activeBookings, totalMachines, totalEarnings, totalEarnings);
    }

    @Transactional(readOnly = true)
    public PagedResponse<DroneBookingResponse> getMyBookings(Long userId, int page, int size) {
        // Get pincodes from seller's service areas to find relevant bookings
        List<String> pincodes = serviceAreaRepository.findByMachine_Seller_Id(userId)
                .stream()
                .map(area -> area.getPincodeMaster().getPincode())
                .distinct()
                .toList();

        int safePage = Math.max(page, 0);
        int safeSize = Math.max(1, Math.min(size, 50));
        var pageable = PageRequest.of(safePage, safeSize,
                Sort.by("bookingDate").descending().and(Sort.by("startTime").descending()));

        var bookingPage = pincodes.isEmpty()
                ? bookingRepository.findAll(pageable)
                : bookingRepository.findByPincodeIn(pincodes, pageable);

        var content = bookingPage.getContent().stream()
                .map(droneBookingService::toResponse)
                .toList();

        return PagedResponse.from(bookingPage, content);
    }

    public List<BannerResponse> getBanners() {
        return List.of(
                new BannerResponse(1L, "Book a Drone", "Spray your fields with precision", "Book Now", "/drone-booking"),
                new BannerResponse(2L, "Tractor on Demand", "Get a tractor at your doorstep", "Explore", "/machine-booking"),
                new BannerResponse(3L, "Farm Planner", "Plan your crop calendar", "Start Planning", "/farm-planner")
        );
    }
}
