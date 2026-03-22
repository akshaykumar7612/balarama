package com.balarama.app.service;

import com.balarama.app.dto.response.JwtResponse;
import com.balarama.app.dto.response.OtpIssuedResponse;

public interface OtpService {
    OtpIssuedResponse requestOtp(String mobile, String clientIp, String userAgent);
    JwtResponse validateOtp(Long otpId, String otpCode, String mobile, String clientIp, String userAgent);
}