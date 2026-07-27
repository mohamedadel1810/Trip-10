package com.trip10.Trip10.dto;

import com.trip10.Trip10.entity.RecurrenceType;
import com.trip10.Trip10.entity.TripDirection;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ScheduledChildTripRequest {

    @NotEmpty(message = "Select at least one child")
    private List<Integer> childIds;

    /** Pick an existing location (shared curated, or one of the customer's own previously-used spots) instead of raw coordinates. */
    private Integer pickupLocationId;

    /** Required only when pickupLocationId is absent — a brand-new spot, auto-saved as this customer's private location for reselection later. */
    private Double pickupLat;

    private Double pickupLng;

    /** Optional display label (e.g. "Home - Zamalek") — purely cosmetic, not used for routing. */
    private String pickupLabel;

    private Integer destinationLocationId;

    private Double destinationLat;

    private Double destinationLng;

    private String destinationLabel;

    @NotNull(message = "Trip direction is required")
    private TripDirection tripDirection;

    @NotNull(message = "Outbound time is required")
    private LocalTime outboundTime;

    /** Required only when tripDirection is ROUND_TRIP. */
    private LocalTime returnTime;

    @NotNull(message = "Recurrence type is required")
    private RecurrenceType recurrenceType;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    /** Required only when recurrenceType is RECURRING — which weekdays it repeats on. */
    private List<DayOfWeek> daysOfWeek;
}
