package com.balarama.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardSummaryResponse {
    private long totalBookings;
    private long activeBookings;
    private long totalMachines;
    private double totalEarnings;
    private double openMarketCredit;
}
