package com.balarama.app.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MachineServiceAreaResponse {
    private String machineServiceAreaId;
    private String machineId;
    private String machineName;
    private Long pincodeMasterId;
    private String pincode;
    private String area;
    private String district;
    private String state;
    private Double serviceRadiusKm;
    private BigDecimal pricing;
    private Boolean available;
}
