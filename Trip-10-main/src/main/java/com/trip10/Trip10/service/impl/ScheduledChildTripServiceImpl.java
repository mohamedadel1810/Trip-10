package com.trip10.Trip10.service.impl;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ChildResponse;
import com.trip10.Trip10.dto.ScheduledChildTripRequest;
import com.trip10.Trip10.dto.ScheduledChildTripResponse;
import com.trip10.Trip10.entity.*;
import com.trip10.Trip10.repos.ChildRepo;
import com.trip10.Trip10.repos.ManagedLocationRepo;
import com.trip10.Trip10.repos.ScheduledChildTripChildRepo;
import com.trip10.Trip10.repos.ScheduledChildTripRepo;
import com.trip10.Trip10.service.AuditService;
import com.trip10.Trip10.service.ScheduledChildTripService;
import com.trip10.Trip10.util.AuditChanges;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduledChildTripServiceImpl implements ScheduledChildTripService {

    private final ScheduledChildTripRepo scheduledChildTripRepo;
    private final ScheduledChildTripChildRepo scheduledChildTripChildRepo;
    private final ChildRepo childRepo;
    private final ManagedLocationRepo managedLocationRepo;
    private final AuditService auditService;

    @Autowired
    public ScheduledChildTripServiceImpl(ScheduledChildTripRepo scheduledChildTripRepo,
                                          ScheduledChildTripChildRepo scheduledChildTripChildRepo,
                                          ChildRepo childRepo,
                                          ManagedLocationRepo managedLocationRepo,
                                          AuditService auditService) {
        this.scheduledChildTripRepo = scheduledChildTripRepo;
        this.scheduledChildTripChildRepo = scheduledChildTripChildRepo;
        this.childRepo = childRepo;
        this.managedLocationRepo = managedLocationRepo;
        this.auditService = auditService;
    }

    // ── location resolution ─────────────────────────────────────────────────

    /** Small carrier so resolveLocation can report a validation error without throwing. */
    private static final class Resolved {
        ManagedLocation location;
        String error;
    }

    /**
     * Resolves a pickup/destination leg to a concrete ManagedLocation: either an
     * existing one the customer is allowed to see (shared curated, or their own
     * private one), or — when no locationId is given — a brand-new private
     * location created from the raw coordinates, so the customer can reselect
     * the same spot next time without retyping it. That new location is never
     * visible to any other customer.
     */
    private Resolved resolveLocation(int customerId, Integer locationId, Double lat, Double lng, String label, String legName) {
        Resolved result = new Resolved();

        if (locationId != null) {
            ManagedLocation location = managedLocationRepo.findByIdAndCustomerIdIsNull(locationId)
                    .or(() -> managedLocationRepo.findByIdAndCustomerId(locationId, customerId))
                    .orElse(null);
            if (location == null) {
                result.error = legName + "LocationId not found or not accessible: " + locationId;
                return result;
            }
            result.location = location;
            return result;
        }

        if (lat == null || lng == null) {
            result.error = legName + "LocationId is required, or provide " + legName + "Lat and " + legName + "Lng";
            return result;
        }

        ManagedLocation created = new ManagedLocation();
        created.setCustomerId(customerId);
        created.setCreatedByCustomerId(customerId);
        created.setCategoryId(null);
        created.setName(label != null && !label.isBlank() ? label : (legName.equals("pickup") ? "Pickup Location" : "Destination Location"));
        created.setLat(lat);
        created.setLng(lng);
        created.setCreatedAt(LocalDateTime.now());
        result.location = managedLocationRepo.save(created);
        return result;
    }

    // ── mapping ──────────────────────────────────────────────────────────────

    private ChildResponse toChildResponse(Child child) {
        ChildResponse r = new ChildResponse();
        r.setId(child.getId());
        r.setName(child.getName());
        r.setDateOfBirth(child.getDateOfBirth());
        r.setAge(child.getDateOfBirth() == null ? 0 : Period.between(child.getDateOfBirth(), LocalDate.now()).getYears());
        r.setPhoneNumber(child.getPhoneNumber());
        return r;
    }

    private List<DayOfWeek> parseDaysOfWeek(String stored) {
        if (stored == null || stored.isBlank()) return List.of();
        return Arrays.stream(stored.split(","))
                .map(DayOfWeek::valueOf)
                .collect(Collectors.toList());
    }

    private String serializeDaysOfWeek(List<DayOfWeek> days) {
        if (days == null || days.isEmpty()) return null;
        return days.stream().map(Enum::name).collect(Collectors.joining(","));
    }

    private ScheduledChildTripResponse toResponse(ScheduledChildTrip trip) {
        List<ChildResponse> children = scheduledChildTripChildRepo.findByScheduledTripId(trip.getId()).stream()
                .map(link -> childRepo.findById(link.getChildId()).orElse(null))
                .filter(child -> child != null)
                .map(this::toChildResponse)
                .collect(Collectors.toList());

        ScheduledChildTripResponse r = new ScheduledChildTripResponse();
        r.setId(trip.getId());
        r.setCustomerId(trip.getCustomerId());
        r.setChildren(children);
        r.setPickupLocationId(trip.getPickupLocationId());
        r.setPickupLat(trip.getPickupLat());
        r.setPickupLng(trip.getPickupLng());
        r.setPickupLabel(trip.getPickupLabel());
        r.setDestinationLocationId(trip.getDestinationLocationId());
        r.setDestinationLat(trip.getDestinationLat());
        r.setDestinationLng(trip.getDestinationLng());
        r.setDestinationLabel(trip.getDestinationLabel());
        r.setTripDirection(trip.getTripDirection());
        r.setOutboundTime(trip.getOutboundTime());
        r.setReturnTime(trip.getReturnTime());
        r.setRecurrenceType(trip.getRecurrenceType());
        r.setStartDate(trip.getStartDate());
        r.setDaysOfWeek(parseDaysOfWeek(trip.getDaysOfWeek()));
        r.setStatus(trip.getStatus());
        r.setCreatedByAdmin(trip.getCreatedByAdminId() != null);
        r.setCreatedAt(trip.getCreatedAt());
        r.setCanceledAt(trip.getCanceledAt());
        return r;
    }

    // ── validation ───────────────────────────────────────────────────────────

    /** Null when valid, otherwise the error response to return instead. */
    private <T> ApiResponse<T> validate(int customerId, ScheduledChildTripRequest request) {
        // Eligibility gate: this trip type only exists for customers with at
        // least one registered child.
        List<Child> customerChildren = childRepo.findByCustomerId(customerId);
        if (customerChildren.isEmpty()) {
            return ApiResponse.forbidden("Customer must have at least one registered child to request this trip type");
        }

        // Ownership: every selected child must actually belong to this customer.
        List<Integer> ownChildIds = customerChildren.stream().map(Child::getId).collect(Collectors.toList());
        for (Integer childId : request.getChildIds()) {
            if (!ownChildIds.contains(childId)) {
                return ApiResponse.notFound("Child not found for this customer: " + childId);
            }
        }

        if (request.getTripDirection() == TripDirection.ROUND_TRIP && request.getReturnTime() == null) {
            return ApiResponse.badRequest("returnTime is required for a ROUND_TRIP");
        }

        if (request.getRecurrenceType() == RecurrenceType.RECURRING
                && (request.getDaysOfWeek() == null || request.getDaysOfWeek().isEmpty())) {
            return ApiResponse.badRequest("Select at least one day of the week for a recurring trip");
        }

        return null;
    }

    private void linkChildren(int scheduledTripId, List<Integer> childIds) {
        for (Integer childId : childIds) {
            ScheduledChildTripChild link = new ScheduledChildTripChild();
            link.setScheduledTripId(scheduledTripId);
            link.setChildId(childId);
            scheduledChildTripChildRepo.save(link);
        }
    }

    // ── reads ────────────────────────────────────────────────────────────────

    @Override
    public ApiResponse<List<ScheduledChildTripResponse>> findAllByCustomer(int customerId) {
        List<ScheduledChildTripResponse> trips = scheduledChildTripRepo.findByCustomerIdOrderByIdDesc(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ApiResponse.success("scheduled trips fetched successfully", trips);
    }

    @Override
    public ApiResponse<ScheduledChildTripResponse> findById(int id, int customerId) {
        return scheduledChildTripRepo.findByIdAndCustomerId(id, customerId)
                .map(trip -> ApiResponse.success("scheduled trip fetched successfully", toResponse(trip)))
                .orElse(ApiResponse.notFound("scheduled trip not found: " + id));
    }

    // ── writes ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ApiResponse<ScheduledChildTripResponse> create(int customerId, ScheduledChildTripRequest request, Integer createdByAdminId) {
        ApiResponse<ScheduledChildTripResponse> invalid = validate(customerId, request);
        if (invalid != null) return invalid;

        Resolved pickup = resolveLocation(customerId, request.getPickupLocationId(), request.getPickupLat(), request.getPickupLng(), request.getPickupLabel(), "pickup");
        if (pickup.error != null) return ApiResponse.badRequest(pickup.error);

        Resolved destination = resolveLocation(customerId, request.getDestinationLocationId(), request.getDestinationLat(), request.getDestinationLng(), request.getDestinationLabel(), "destination");
        if (destination.error != null) return ApiResponse.badRequest(destination.error);

        ScheduledChildTrip trip = new ScheduledChildTrip();
        trip.setCustomerId(customerId);
        trip.setCreatedByAdminId(createdByAdminId);
        trip.setPickupLocationId(pickup.location.getId());
        trip.setPickupLat(pickup.location.getLat());
        trip.setPickupLng(pickup.location.getLng());
        trip.setPickupLabel(request.getPickupLabel() != null ? request.getPickupLabel() : pickup.location.getName());
        trip.setDestinationLocationId(destination.location.getId());
        trip.setDestinationLat(destination.location.getLat());
        trip.setDestinationLng(destination.location.getLng());
        trip.setDestinationLabel(request.getDestinationLabel() != null ? request.getDestinationLabel() : destination.location.getName());
        trip.setTripDirection(request.getTripDirection());
        trip.setOutboundTime(request.getOutboundTime());
        trip.setReturnTime(request.getTripDirection() == TripDirection.ROUND_TRIP ? request.getReturnTime() : null);
        trip.setRecurrenceType(request.getRecurrenceType());
        trip.setStartDate(request.getStartDate());
        trip.setDaysOfWeek(request.getRecurrenceType() == RecurrenceType.RECURRING
                ? serializeDaysOfWeek(request.getDaysOfWeek()) : null);
        trip.setStatus(ScheduleStatus.ACTIVE);
        trip.setCreatedAt(LocalDateTime.now());

        ScheduledChildTrip saved = scheduledChildTripRepo.save(trip);
        linkChildren(saved.getId(), request.getChildIds());

        auditService.record(AuditEntityType.SCHEDULED_CHILD_TRIP, saved.getId(), AuditAction.CREATE, customerId,
                AuditChanges.create()
                        .putInitial("childIds", request.getChildIds())
                        .putInitial("pickupLocationId", saved.getPickupLocationId())
                        .putInitial("pickup", saved.getPickupLat() + "," + saved.getPickupLng())
                        .putInitial("destinationLocationId", saved.getDestinationLocationId())
                        .putInitial("destination", saved.getDestinationLat() + "," + saved.getDestinationLng())
                        .putInitial("tripDirection", saved.getTripDirection())
                        .putInitial("recurrenceType", saved.getRecurrenceType())
                        .putInitial("startDate", saved.getStartDate()));

        return ApiResponse.created("scheduled trip created successfully", toResponse(saved));
    }

    @Override
    @Transactional
    public ApiResponse<ScheduledChildTripResponse> update(int id, int customerId, ScheduledChildTripRequest request) {
        ScheduledChildTrip trip = scheduledChildTripRepo.findByIdAndCustomerId(id, customerId).orElse(null);
        if (trip == null) return ApiResponse.notFound("scheduled trip not found: " + id);

        if (trip.getStatus() == ScheduleStatus.CANCELED) {
            return ApiResponse.badRequest("Cannot update a canceled trip");
        }

        ApiResponse<ScheduledChildTripResponse> invalid = validate(customerId, request);
        if (invalid != null) return invalid;

        Resolved pickup = resolveLocation(customerId, request.getPickupLocationId(), request.getPickupLat(), request.getPickupLng(), request.getPickupLabel(), "pickup");
        if (pickup.error != null) return ApiResponse.badRequest(pickup.error);

        Resolved destination = resolveLocation(customerId, request.getDestinationLocationId(), request.getDestinationLat(), request.getDestinationLng(), request.getDestinationLabel(), "destination");
        if (destination.error != null) return ApiResponse.badRequest(destination.error);

        AuditChanges changes = AuditChanges.create()
                .put("pickupLocationId", trip.getPickupLocationId(), pickup.location.getId())
                .put("pickupLat", trip.getPickupLat(), pickup.location.getLat())
                .put("pickupLng", trip.getPickupLng(), pickup.location.getLng())
                .put("destinationLocationId", trip.getDestinationLocationId(), destination.location.getId())
                .put("destinationLat", trip.getDestinationLat(), destination.location.getLat())
                .put("destinationLng", trip.getDestinationLng(), destination.location.getLng())
                .put("tripDirection", trip.getTripDirection(), request.getTripDirection())
                .put("outboundTime", trip.getOutboundTime(), request.getOutboundTime())
                .put("recurrenceType", trip.getRecurrenceType(), request.getRecurrenceType())
                .put("startDate", trip.getStartDate(), request.getStartDate());

        trip.setPickupLocationId(pickup.location.getId());
        trip.setPickupLat(pickup.location.getLat());
        trip.setPickupLng(pickup.location.getLng());
        trip.setPickupLabel(request.getPickupLabel() != null ? request.getPickupLabel() : pickup.location.getName());
        trip.setDestinationLocationId(destination.location.getId());
        trip.setDestinationLat(destination.location.getLat());
        trip.setDestinationLng(destination.location.getLng());
        trip.setDestinationLabel(request.getDestinationLabel() != null ? request.getDestinationLabel() : destination.location.getName());
        trip.setTripDirection(request.getTripDirection());
        trip.setOutboundTime(request.getOutboundTime());
        trip.setReturnTime(request.getTripDirection() == TripDirection.ROUND_TRIP ? request.getReturnTime() : null);
        trip.setRecurrenceType(request.getRecurrenceType());
        trip.setStartDate(request.getStartDate());
        trip.setDaysOfWeek(request.getRecurrenceType() == RecurrenceType.RECURRING
                ? serializeDaysOfWeek(request.getDaysOfWeek()) : null);

        scheduledChildTripRepo.save(trip);

        // Simplest correct way to keep the child list in sync: drop and re-link.
        scheduledChildTripChildRepo.deleteByScheduledTripId(trip.getId());
        linkChildren(trip.getId(), request.getChildIds());

        if (!changes.isEmpty()) {
            auditService.record(AuditEntityType.SCHEDULED_CHILD_TRIP, trip.getId(), AuditAction.UPDATE, customerId, changes);
        }

        return ApiResponse.success("scheduled trip updated successfully", toResponse(trip));
    }

    @Override
    @Transactional
    public ApiResponse<Void> cancel(int id, int customerId) {
        return scheduledChildTripRepo.findByIdAndCustomerId(id, customerId)
                .map(trip -> {
                    if (trip.getStatus() == ScheduleStatus.CANCELED) {
                        return ApiResponse.<Void>badRequest("Trip is already canceled");
                    }

                    trip.setStatus(ScheduleStatus.CANCELED);
                    trip.setCanceledAt(LocalDateTime.now());
                    scheduledChildTripRepo.save(trip);

                    auditService.record(AuditEntityType.SCHEDULED_CHILD_TRIP, trip.getId(), AuditAction.UPDATE, customerId,
                            AuditChanges.create().put("status", ScheduleStatus.ACTIVE, ScheduleStatus.CANCELED));

                    return ApiResponse.<Void>success("scheduled trip canceled successfully", null);
                })
                .orElse(ApiResponse.notFound("scheduled trip not found: " + id));
    }
}
