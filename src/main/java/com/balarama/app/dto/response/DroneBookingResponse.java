package com.balarama.app.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;

import com.balarama.app.model.enums.SprayAreaUnit;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DroneBookingResponse {
    String bookingReference;
    @JsonFormat(pattern = "dd-MM-yyyy")
    LocalDate bookingDate;
    LocalTime startTime;
    LocalTime endTime;
    Integer durationMinutes;
    String pincode;
    Double sprayAreaInAcres;
    Double sprayAreaInSquareFeet;
    SprayAreaUnit sprayAreaUnit;
    String notes;
    Boolean active;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    OffsetDateTime createdAt;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    OffsetDateTime updatedAt;
}
