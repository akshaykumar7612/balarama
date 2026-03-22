package com.balarama.app.model;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

import com.balarama.app.model.enums.DriverType;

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
@Table(name = "machine_driver")
public class MachineDriver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "machine_id", nullable = false)
    private MachineRegistry machine;

    @Column(name = "machine_driver_id", nullable = false, unique = true, length = 32)
    private String machineDriverId;

    @Enumerated(EnumType.STRING)
    @Column(name = "driver_type", nullable = false, length = 10)
    private DriverType driverType;

    @Column(name = "driver_name", nullable = false, length = 128)
    private String driverName;

    @Column(name = "driver_mobile", nullable = false, length = 20)
    private String driverMobile;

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
        if (this.machineDriverId == null) {
            this.machineDriverId = generateDriverId();
        }
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = OffsetDateTime.now(IST_ZONE);
    }

    private String generateDriverId() {
        return "DRV-" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 8).toUpperCase();
    }
}
