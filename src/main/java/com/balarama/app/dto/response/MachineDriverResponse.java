package com.balarama.app.dto.response;

import java.time.OffsetDateTime;

import com.balarama.app.model.enums.DriverType;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MachineDriverResponse {
    String machineDriverId;
    String machineId;
    String machineName;
    DriverType driverType;
    String driverName;
    String driverMobile;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    OffsetDateTime createdAt;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    OffsetDateTime updatedAt;
}
