package com.balarama.app.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;

import com.balarama.app.model.enums.SprayAreaUnit;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DroneBookingRequest {
    @Size(max = 32)
    private String bookingReference;

    @NotNull
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate bookingDate;

    @NotNull
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @NotNull
    @Min(15)
    private Integer durationMinutes;

    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$", message = "Pincode must be 6 digits")
    private String pincode;

    @NotNull
    @DecimalMin(value = "0.1")
    private Double sprayArea;

    @NotNull
    private SprayAreaUnit sprayAreaUnit;

    @Size(max = 512)
    private String notes;
}
