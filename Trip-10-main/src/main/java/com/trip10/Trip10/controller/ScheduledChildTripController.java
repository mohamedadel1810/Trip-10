package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ScheduledChildTripRequest;
import com.trip10.Trip10.dto.ScheduledChildTripResponse;
import com.trip10.Trip10.service.ScheduledChildTripService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/customer/scheduledChildTrip")
public class ScheduledChildTripController {

    private final ScheduledChildTripService scheduledChildTripService;

    @Autowired
    public ScheduledChildTripController(ScheduledChildTripService scheduledChildTripService) {
        this.scheduledChildTripService = scheduledChildTripService;
    }

    private int currentCustomerId(Authentication authentication) {
        return Integer.parseInt(authentication.getName());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ScheduledChildTripResponse>>> getAll(Authentication authentication) {
        return scheduledChildTripService.findAllByCustomer(currentCustomerId(authentication)).toResponseEntity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScheduledChildTripResponse>> getOne(Authentication authentication, @PathVariable int id) {
        return scheduledChildTripService.findById(id, currentCustomerId(authentication)).toResponseEntity();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScheduledChildTripResponse>> create(Authentication authentication, @Valid @RequestBody ScheduledChildTripRequest request) {
        // createdByAdminId is null here — this is the self-service path.
        return scheduledChildTripService.create(currentCustomerId(authentication), request, null).toResponseEntity();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ScheduledChildTripResponse>> update(Authentication authentication, @PathVariable int id, @Valid @RequestBody ScheduledChildTripRequest request) {
        return scheduledChildTripService.update(id, currentCustomerId(authentication), request).toResponseEntity();
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(Authentication authentication, @PathVariable int id) {
        return scheduledChildTripService.cancel(id, currentCustomerId(authentication)).toResponseEntity();
    }
}
