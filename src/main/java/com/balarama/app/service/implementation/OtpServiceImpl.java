package com.balarama.app.service.implementation;

import com.balarama.app.dto.response.JwtResponse;
import com.balarama.app.dto.response.OtpIssuedResponse;
import com.balarama.app.model.LoginHistory;
import com.balarama.app.model.OtpHistory;
import com.balarama.app.model.User;
import com.balarama.app.repository.LoginHistoryRepository;
import com.balarama.app.repository.OtpHistoryRepository;
import com.balarama.app.repository.UserRepository;
import com.balarama.app.security.jwt.JwtUtils;
import com.balarama.app.service.OtpService;
import com.balarama.app.service.SmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class OtpServiceImpl implements OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpServiceImpl.class);

    private static final Duration OTP_TTL = Duration.ofMinutes(5);
    private static final int MAX_OTP_PER_15_MIN = 5;

    @Autowired private OtpHistoryRepository otpRepo;
    @Autowired private LoginHistoryRepository loginRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private JwtUtils jwtUtils;
    @Autowired private SmsService sms;

    private final Random random = new Random();

    @Override
    public OtpIssuedResponse requestOtp(String mobile, String clientIp, String userAgent) {
        log.info("OTP request received for mobile={} from IP={} with User-Agent={}", mobile, clientIp, userAgent);
        try {
            Instant now = Instant.now();
            long recent = otpRepo.countByMobileAndCreatedAtAfter(mobile, now.minus(Duration.ofMinutes(15)));
            log.debug("Recent OTP count for mobile={} in the last 15 minutes: {}", mobile, recent);

            if (recent >= MAX_OTP_PER_15_MIN) {
                log.warn("Rate limit exceeded for mobile={}", mobile);
                throw new IllegalStateException("Too many OTP requests. Please try later.");
            }

            String code = "%04d".formatted(random.nextInt(10000));
            log.debug("Generated OTP={} for mobile={} (DEV ONLY, do not log in production)", code, mobile);

            OtpHistory rec = new OtpHistory();
            rec.setMobile(mobile);
            rec.setOtpCode(code);
            rec.setCreatedAt(now);
            rec.setExpiresAt(now.plus(OTP_TTL));
            rec.setClientIp(clientIp);
            rec.setUserAgent(userAgent);
            otpRepo.save(rec);

            log.info("OTP record saved with id={} for mobile={} (expires at {})", rec.getId(), mobile, rec.getExpiresAt());
            sms.send(mobile, "Your login OTP is " + code + ". It expires in " + OTP_TTL.toMinutes() + " minutes.");
            log.debug("SMS sent to mobile={}", mobile);

            return new OtpIssuedResponse(rec.getId(), code);
        } catch (RuntimeException ex) {
            log.error("Error during OTP request for mobile={}: {}", mobile, ex.getMessage(), ex);
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error during OTP request for mobile={}", mobile, ex);
            throw new RuntimeException("Failed to request OTP", ex);
        }
    }

    @Override
    public JwtResponse validateOtp(Long otpId, String otpCode, String mobile, String clientIp, String userAgent) {
        log.info("OTP validation request received for otpId={} mobile={} from IP={} with User-Agent={}", otpId, mobile, clientIp, userAgent);
        try {
            OtpHistory rec = otpRepo.findById(otpId).orElse(null);
            if (rec == null) {
                log.warn("OTP record not found for otpId={}", otpId);
                throw new IllegalArgumentException("OTP not found");
            }
            log.debug("Found OTP record: id={} mobile={} createdAt={} expiresAt={} used={}",
                    rec.getId(), rec.getMobile(), rec.getCreatedAt(), rec.getExpiresAt(), rec.isUsed());

            if (rec.isUsed()) {
                log.warn("OTP already used for otpId={}", otpId);
                throw new IllegalArgumentException("OTP already used");
            }
            if (!rec.getOtpCode().equals(otpCode)) {
                log.warn("OTP mismatch for otpId={} provided={} expected=****", otpId, otpCode);
                throw new IllegalArgumentException("Invalid OTP");
            }
            if (rec.getExpiresAt().isBefore(Instant.now())) {
                log.warn("OTP expired for otpId={} expiresAt={}", otpId, rec.getExpiresAt());
                throw new IllegalArgumentException("OTP expired");
            }

            rec.setUsed(true);
            rec.setUsedAt(Instant.now());
            otpRepo.save(rec);
            log.info("OTP marked as used for otpId={}", otpId);

            User user = userRepo.findByMobile(rec.getMobile()).orElse(null);
            if (user == null) {
                log.warn("User not found for mobile={} (from OTP record)", rec.getMobile());
                throw new IllegalArgumentException("User not found for mobile");
            }
            log.debug("User resolved: id={} username={}", user.getId(), user.getUsername());

            var principal = UserDetailsImpl.build(user);
            Map<String, Object> additionalClaims = new HashMap<>();
            additionalClaims.put("canCreateMachine", true);
            String token = jwtUtils.generateTokenWithClaims(principal.getUsername(), additionalClaims);
            List<String> roles = principal.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());
            log.info("JWT generated for userId={} roles={}", user.getId(), roles);

            LoginHistory lh = new LoginHistory();
            lh.setUserId(user.getId());
            lh.setMobile(mobile); // provided mobile for auditing
            lh.setSuccess(true);
            lh.setClientIp(clientIp);
            lh.setUserAgent(userAgent);
            lh.setReason("OTP_LOGIN");
            loginRepo.save(lh);
            log.debug("Login history saved for userId={} mobile={}", user.getId(), mobile);

            return new JwtResponse(token, user.getId(), user.getUsername(), user.getEmail(), roles);
        } catch (RuntimeException ex) {
            log.error("Error during OTP validation for otpId={} mobile={}: {}", otpId, mobile, ex.getMessage(), ex);
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error during OTP validation for otpId={} mobile={}", otpId, mobile, ex);
            throw new RuntimeException("Failed to validate OTP", ex);
        }
    }
}