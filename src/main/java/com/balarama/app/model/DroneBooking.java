package com.balarama.app.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import com.balarama.app.model.enums.SprayAreaUnit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "drone_booking")
public class DroneBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_reference", nullable = false, unique = true, length = 32)
    private String bookingReference;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "pincode", nullable = false, length = 10)
    private String pincode;

    @Column(name = "spray_area_in_acres", nullable = false)
    private Double sprayAreaInAcres;

    @Enumerated(EnumType.STRING)
    @Column(name = "area_unit", nullable = false, length = 16)
    private SprayAreaUnit areaUnit;

    @Column(name = "notes", length = 512)
    private String notes;

    @Column(name = "is_active", nullable = false)
    private Boolean active = Boolean.TRUE;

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
        this.active = Boolean.TRUE;
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = OffsetDateTime.now(IST_ZONE);
    }
}
