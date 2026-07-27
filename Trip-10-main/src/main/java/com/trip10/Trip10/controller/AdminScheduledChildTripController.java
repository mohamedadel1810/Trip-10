package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ScheduledChildTripRequest;
import com.trip10.Trip10.dto.ScheduledChildTripResponse;
import com.trip10.Trip10.entity.Admin;
import com.trip10.Trip10.repos.CustomerRepo;
import com.trip10.Trip10.service.PermissionCheckService;
import com.trip10.Trip10.service.ScheduledChildTripService;
import com.trip10.Trip10.service.adminservice.AdminSecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customer/{customerId}/scheduledChildTrip")
public class AdminScheduledChildTripController {

    private final ScheduledChildTripService scheduledChildTripService;
    private final CustomerRepo customerRepo;
    private final AdminSecurityService adminSecurityService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public AdminScheduledChildTripController(ScheduledChildTripService scheduledChildTripService,
                                              CustomerRepo customerRepo,
                                              AdminSecurityService adminSecurityService,
                                              PermissionCheckService permissionCheckService) {
        this.scheduledChildTripService = scheduledChildTripService;
        this.customerRepo = customerRepo;
        this.adminSecurityService = adminSecurityService;
        this.permissionCheckService = permissionCheckService;
    }

    /** Same guard as AdminChildController — reuses the canManageCustomers permission. */
    private <T> ApiResponse<T> guard(int customerId) {
        Admin admin = adminSecurityService.getCurrentAdmin();
        if (!permissionCheckService.canManageCustomers(admin)) {
            return ApiResponse.forbidden("Admin cannot manage customers");
        }
        if (customerRepo.findById(customerId).isEmpty()) {
            return ApiResponse.notFound("Customer not found: " + customerId);
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ScheduledChildTripResponse>>> getAll(@PathVariable int customerId) {
        ApiResponse<List<ScheduledChildTripResponse>> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return scheduledChildTripService.findAllByCustomer(customerId).toResponseEntity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScheduledChildTripResponse>> getOne(@PathVariable int customerId, @PathVariable int id) {
        ApiResponse<ScheduledChildTripResponse> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return scheduledChildTripService.findById(id, customerId).toResponseEntity();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScheduledChildTripResponse>> create(@PathVariable int customerId, @Valid @RequestBody ScheduledChildTripRequest request) {
        ApiResponse<ScheduledChildTripResponse> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        Admin admin = adminSecurityService.getCurrentAdmin();
        return scheduledChildTripService.create(customerId, request, admin.getId()).toResponseEntity();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ScheduledChildTripResponse>> update(@PathVariable int customerId, @PathVariable int id, @Valid @RequestBody ScheduledChildTripRequest request) {
        ApiResponse<ScheduledChildTripResponse> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return scheduledChildTripService.update(id, customerId, request).toResponseEntity();
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable int customerId, @PathVariable int id) {
        ApiResponse<Void> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return scheduledChildTripService.cancel(id, customerId).toResponseEntity();
    }
}
