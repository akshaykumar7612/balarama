package com.balarama.app.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Data
@Entity
@Table(name = "login_history", indexes = {
    @Index(name = "idx_login_user_created", columnList = "userId,createdAt")
})
public class LoginHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @Column(length = 20)
    private String mobile;

    @Column(nullable = false)
    private boolean success;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column(length = 45)
    private String clientIp;

    @Column(length = 255)
    private String userAgent;

    @Column(length = 100)
    private String reason;
}