package com.balarama.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class MachineRegistryResponse {
    private String machineId;
    private String machineName;
    private String machineType;
    private int manufacturingYear;
    private int horsepower;
    private String sellerUsername;
    private Instant createdAt;
}
