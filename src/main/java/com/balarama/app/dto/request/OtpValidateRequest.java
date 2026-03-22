package com.balarama.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OtpValidateRequest {
    @NotNull
    private Long otpId;

    @NotBlank
    private String otp;

    @NotBlank
    private String mobile; // included for auditing purpose
}