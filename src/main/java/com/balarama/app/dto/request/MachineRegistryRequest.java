package com.balarama.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MachineRegistryRequest {

    @NotBlank
    private String machineId;

    @NotBlank
    private String machineName;

    @NotBlank
    private String machineType;

    @NotNull
    private Integer manufacturingYear;

    @NotNull
    private Integer horsepower;

    @NotBlank
    private String sellerUsername;
}
