package com.trip10.Trip10.dto;

import com.trip10.Trip10.entity.RecurrenceType;
import com.trip10.Trip10.entity.ScheduleStatus;
import com.trip10.Trip10.entity.TripDirection;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class ScheduledChildTripResponse {
    private int id;
    private int customerId;
    private List<ChildResponse> children;
    private Integer pickupLocationId;
    private double pickupLat;
    private double pickupLng;
    private String pickupLabel;
    private Integer destinationLocationId;
    private double destinationLat;
    private double destinationLng;
    private String destinationLabel;
    private TripDirection tripDirection;
    private LocalTime outboundTime;
    private LocalTime returnTime;
    private RecurrenceType recurrenceType;
    private LocalDate startDate;
    private List<DayOfWeek> daysOfWeek;
    private ScheduleStatus status;
    private boolean createdByAdmin;
    private LocalDateTime createdAt;
    private LocalDateTime canceledAt;
}
