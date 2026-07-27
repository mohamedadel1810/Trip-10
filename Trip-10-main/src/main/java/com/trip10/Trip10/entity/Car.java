package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "car")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int carId;

    /** The driver who owns this car. */
    @Column(name = "driver_id", nullable = false)
    private int driverId;

    @Column(name = "doc_id")
    private int docId;

    /** FK to car_brand — admin-managed lookup, selected by the driver. */
    @Column(name = "car_brand_id", nullable = false)
    private int carBrandId;

    /** FK to car_model — must belong to carBrandId. */
    @Column(name = "car_model_id", nullable = false)
    private int carModelId;

    /** FK to vehicle_type — admin-managed lookup, selected by the driver. */
    @Column(name = "vehicle_type_id", nullable = false)
    private int vehicleTypeId;

    @Column(name = "color",nullable = false)
    private String color;
    @Column(name = "plate_number",nullable = false,unique = true)
    private String plateNumber;

    @Column(name = "created_at")
    private LocalDateTime createdAt;


    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status")
    private VerificationStatus verificationStatus;

}
