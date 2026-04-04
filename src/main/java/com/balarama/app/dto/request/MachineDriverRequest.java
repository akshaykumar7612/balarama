package com.balarama.app.dto.request;

import com.balarama.app.model.enums.DriverType;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MachineDriverRequest {
    private String driverId;

    private String machineId;

    private DriverType driverType;

    @Size(max = 128)
    private String driverName;

    @Pattern(regexp = "^\\d{10}$", message = "Mobile number must be 10 digits")
    private String driverMobile;
}
