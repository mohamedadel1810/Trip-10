package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ChildRequest;
import com.trip10.Trip10.dto.ChildResponse;
import com.trip10.Trip10.entity.Admin;
import com.trip10.Trip10.repos.CustomerRepo;
import com.trip10.Trip10.service.ChildService;
import com.trip10.Trip10.service.PermissionCheckService;
import com.trip10.Trip10.service.adminservice.AdminSecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/customer/{customerId}/child")
public class AdminChildController {

    private final ChildService childService;
    private final CustomerRepo customerRepo;
    private final AdminSecurityService adminSecurityService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public AdminChildController(ChildService childService,
                                 CustomerRepo customerRepo,
                                 AdminSecurityService adminSecurityService,
                                 PermissionCheckService permissionCheckService) {
        this.childService = childService;
        this.customerRepo = customerRepo;
        this.adminSecurityService = adminSecurityService;
        this.permissionCheckService = permissionCheckService;
    }

    /**
     * Returns null when the calling admin may manage this customer's children,
     * otherwise the error response to return instead (missing permission, or
     * a customer id that doesn't exist — the latter would otherwise surface as
     * a raw foreign-key violation on insert).
     */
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
    public ResponseEntity<ApiResponse<List<ChildResponse>>> getChildren(@PathVariable int customerId) {
        ApiResponse<List<ChildResponse>> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return childService.findAllByCustomer(customerId).toResponseEntity();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ChildResponse>> getChild(@PathVariable int customerId, @PathVariable int id) {
        ApiResponse<ChildResponse> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return childService.findById(id, customerId).toResponseEntity();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChildResponse>> addChild(@PathVariable int customerId, @Valid @RequestBody ChildRequest request) {
        ApiResponse<ChildResponse> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return childService.create(customerId, request).toResponseEntity();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ChildResponse>> updateChild(@PathVariable int customerId, @PathVariable int id, @RequestBody ChildRequest request) {
        ApiResponse<ChildResponse> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return childService.update(id, customerId, request).toResponseEntity();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteChild(@PathVariable int customerId, @PathVariable int id) {
        ApiResponse<Void> denied = guard(customerId);
        if (denied != null) return denied.toResponseEntity();

        return childService.delete(id, customerId).toResponseEntity();
    }
}
