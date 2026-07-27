package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * A recurring or one-time school-run style trip request for one or more of a
 * customer's children — SCHEDULE_CHILDREN_TRIP. Deliberately a separate table
 * from `trip`: that entity models a single point-to-point ride instance
 * (distance/price/one startTime), while this models a standing request
 * (recurrence, mirrored round-trip legs, multiple children) that doesn't
 * generate individual ride instances yet.
 */
@Entity
@Table(name = "scheduled_child_trip")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ScheduledChildTrip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "customer_id", nullable = false)
    private int customerId;

    /** Set when an admin created this on the customer's behalf; null for self-service. */
    @Column(name = "created_by_admin_id")
    private Integer createdByAdminId;

    /**
     * The ManagedLocation this pickup resolves to — either a shared curated one the
     * customer picked, or a private one auto-created from raw coordinates. Always set
     * for trips created after this field was introduced; null for older rows that
     * predate it (their pickupLat/Lng/Label below remain the source of truth).
     */
    @Column(name = "pickup_location_id")
    private Integer pickupLocationId;

    @Column(name = "pickup_lat", nullable = false)
    private double pickupLat;

    @Column(name = "pickup_lng", nullable = false)
    private double pickupLng;

    /** Optional human-readable label (e.g. "Home - Zamalek") — display only, never used for routing. */
    @Column(name = "pickup_label")
    private String pickupLabel;

    /** Same as pickupLocationId, for the destination leg. */
    @Column(name = "destination_location_id")
    private Integer destinationLocationId;

    @Column(name = "destination_lat", nullable = false)
    private double destinationLat;

    @Column(name = "destination_lng", nullable = false)
    private double destinationLng;

    @Column(name = "destination_label")
    private String destinationLabel;

    @Enumerated(EnumType.STRING)
    @Column(name = "trip_direction", nullable = false)
    private TripDirection tripDirection;

    /** Time of day for the outbound (pickup -> destination) leg. */
    @Column(name = "outbound_time", nullable = false)
    private LocalTime outboundTime;

    /** Time of day for the return (destination -> pickup) leg — only set when ROUND_TRIP. */
    @Column(name = "return_time")
    private LocalTime returnTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "recurrence_type", nullable = false)
    private RecurrenceType recurrenceType;

    /** First date this schedule is active — for ONE_TIME, the trip date itself. */
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** Comma-separated java.time.DayOfWeek names (e.g. "MONDAY,TUESDAY,WEDNESDAY") — only set when RECURRING. */
    @Column(name = "days_of_week")
    private String daysOfWeek;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ScheduleStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "canceled_at")
    private LocalDateTime canceledAt;
}
