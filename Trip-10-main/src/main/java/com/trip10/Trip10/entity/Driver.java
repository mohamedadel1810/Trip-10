package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "driver")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "driverName", nullable = false)
    private String name;
    @Column(name = "email",nullable = false,unique = true)
    private String email;
    @Column(name = "password", nullable = false)
    private String password;
    @Column(name = "phone_number", nullable = false,unique = true)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_status")
    private VerificationStatus authStatus = VerificationStatus.PENDING;

    @Column(name = "otp_verification")
    private boolean otpVerification;

    @Column(name = "otp_code")
    private String otpCode;

    @Column(name = "otp_expires_at")
    private LocalDateTime otpExpiresAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "driver_type")
    private DriverType driverType;

    /** Set only for a COMPANY_SUB_DRIVER — the id of the COMPANY_DRIVER that created and manages them. Null for INDIVIDUAL_DRIVER and COMPANY_DRIVER. */
    @Column(name = "parent_driver_id")
    private Integer parentDriverId;

    /** True for a newly created sub-driver with an auto-generated password — they must set their own on first login. */
    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword = false;

}

