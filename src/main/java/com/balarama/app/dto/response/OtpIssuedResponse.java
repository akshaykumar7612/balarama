package com.balarama.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpIssuedResponse {
    private Long otpId;
    private String otp; // 4-digit OTP (only for dev/debug)
}