package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.CreateSubDriverRequest;
import com.trip10.Trip10.dto.DriverRequest;
import com.trip10.Trip10.dto.DriverResponse;
import com.trip10.Trip10.dto.UpdateUserRequest;
import com.trip10.Trip10.entity.Admin;
import com.trip10.Trip10.service.DriverService;
import com.trip10.Trip10.service.PermissionCheckService;
import com.trip10.Trip10.service.adminservice.AdminSecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/driver")
public class AdminDriverController {

    private final DriverService driverService;
    private final AdminSecurityService adminSecurityService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public AdminDriverController(DriverService driverService, AdminSecurityService adminSecurityService, PermissionCheckService permissionCheckService) {
        this.driverService = driverService;
        this.adminSecurityService = adminSecurityService;
        this.permissionCheckService = permissionCheckService;
    }

    private <T> ApiResponse<T> guard() {
        Admin admin = adminSecurityService.getCurrentAdmin();
        if (!permissionCheckService.canManageDrivers(admin)) {
            return ApiResponse.forbidden("Admin cannot manage drivers");
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DriverResponse>>> getAll() {
        return ApiResponse.success("drivers fetched successfully", driverService.findAll()).toResponseEntity();
    }

    /** Admin-created driver — same registration path as self-service, just gated behind canManageDrivers instead of being open. */
    @PostMapping
    public ResponseEntity<ApiResponse<DriverResponse>> create(@Valid @RequestBody DriverRequest request) {
        ApiResponse<DriverResponse> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return driverService.create(request).toResponseEntity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> getDriver(@PathVariable int id) {
        return driverService.findById(id).toResponseEntity();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DriverResponse>> updateDriver(@PathVariable int id, @RequestBody UpdateUserRequest request) {
        ApiResponse<DriverResponse> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return driverService.update(id, request).toResponseEntity();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDriver(@PathVariable int id) {
        ApiResponse<Void> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return driverService.deleteById(id).toResponseEntity();
    }

    /** Admin creating a sub-driver on behalf of a COMPANY_DRIVER — same COMPANY-type validation as the driver self-service path. */
    @PostMapping("/{id}/subDriver")
    public ResponseEntity<ApiResponse<DriverResponse>> createSubDriver(@PathVariable int id, @Valid @RequestBody CreateSubDriverRequest request) {
        ApiResponse<DriverResponse> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return driverService.createSubDriver(id, request).toResponseEntity();
    }

    @GetMapping("/{id}/subDriver")
    public ResponseEntity<ApiResponse<List<DriverResponse>>> getSubDrivers(@PathVariable int id) {
        ApiResponse<List<DriverResponse>> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return driverService.findSubDrivers(id).toResponseEntity();
    }

    @DeleteMapping("/{id}/subDriver/{subDriverId}")
    public ResponseEntity<ApiResponse<Void>> removeSubDriver(@PathVariable int id, @PathVariable int subDriverId) {
        ApiResponse<Void> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return driverService.removeSubDriver(id, subDriverId).toResponseEntity();
    }
}
