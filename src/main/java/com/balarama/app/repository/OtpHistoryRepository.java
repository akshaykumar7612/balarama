package com.balarama.app.repository;

import com.balarama.app.model.OtpHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface OtpHistoryRepository extends JpaRepository<OtpHistory, Long> {
    Optional<OtpHistory> findFirstByMobileAndOtpCodeAndUsedFalseOrderByCreatedAtDesc(String mobile, String otpCode);
    long countByMobileAndCreatedAtAfter(String mobile, Instant after);
}