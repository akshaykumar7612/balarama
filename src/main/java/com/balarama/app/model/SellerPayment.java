package com.balarama.app.model;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

import com.balarama.app.model.enums.SellerPaymentType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "seller_payment")
public class SellerPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(name = "seller_payment_id", nullable = false, unique = true, length = 32)
    private String sellerPaymentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", nullable = false, length = 20)
    private SellerPaymentType paymentType;

    @Column(name = "account_number", length = 32)
    private String accountNumber;

    @Column(name = "ifsc_code", length = 16)
    private String ifscCode;

    @Column(name = "bank_name", length = 256)
    private String bankName;

    @Column(name = "branch_name", length = 256)
    private String branchName;

    @Column(name = "upi_id", length = 128)
    private String upiId;

    @Column(name = "upi_number", length = 20)
    private String upiNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    @PrePersist
    private void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(IST_ZONE);
        this.createdAt = now;
        this.updatedAt = now;
        if (this.sellerPaymentId == null) {
            this.sellerPaymentId = generateSellerPaymentId();
        }
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = OffsetDateTime.now(IST_ZONE);
    }

    private String generateSellerPaymentId() {
        return "SPY-" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8).toUpperCase();
    }
}
