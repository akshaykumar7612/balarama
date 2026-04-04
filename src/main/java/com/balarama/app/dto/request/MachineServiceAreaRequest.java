package com.balarama.app.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MachineServiceAreaRequest {
    // Only needed for update, not create (auto-generated on create)
    private String machineServiceAreaId;

    @NotBlank
    private String machineId;

    @NotNull
    private Long pincodeMasterId;

    @NotBlank
    private String area;

    @NotBlank
    private String district;

    @NotBlank
    private String state;

    @NotNull
    @DecimalMin("0.1")
    private Double serviceRadiusKm;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal pricing;

    @NotNull
    private Boolean available;
}
