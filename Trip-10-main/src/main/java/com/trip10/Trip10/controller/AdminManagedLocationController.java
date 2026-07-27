package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ManagedLocationImportRequest;
import com.trip10.Trip10.dto.ManagedLocationRenameRequest;
import com.trip10.Trip10.dto.ManagedLocationResponse;
import com.trip10.Trip10.entity.Admin;
import com.trip10.Trip10.service.ManagedLocationService;
import com.trip10.Trip10.service.PermissionCheckService;
import com.trip10.Trip10.service.adminservice.AdminSecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/managedLocation")
public class AdminManagedLocationController {

    private final ManagedLocationService managedLocationService;
    private final AdminSecurityService adminSecurityService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public AdminManagedLocationController(ManagedLocationService managedLocationService,
                                           AdminSecurityService adminSecurityService,
                                           PermissionCheckService permissionCheckService) {
        this.managedLocationService = managedLocationService;
        this.adminSecurityService = adminSecurityService;
        this.permissionCheckService = permissionCheckService;
    }

    private <T> ApiResponse<T> guard(Admin admin) {
        if (!permissionCheckService.canManageMasterData(admin)) {
            return ApiResponse.forbidden("Admin cannot manage master data");
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ManagedLocationResponse>>> getAll(
            @RequestParam(required = false) Integer categoryId) {
        Admin admin = adminSecurityService.getCurrentAdmin();
        ApiResponse<List<ManagedLocationResponse>> denied = guard(admin);
        if (denied != null) return denied.toResponseEntity();

        return ApiResponse.success("locations fetched successfully", managedLocationService.findAll(categoryId)).toResponseEntity();
    }

    @PostMapping("/import")
    public ResponseEntity<ApiResponse<List<ManagedLocationResponse>>> importBatch(@Valid @RequestBody ManagedLocationImportRequest request) {
        Admin admin = adminSecurityService.getCurrentAdmin();
        ApiResponse<List<ManagedLocationResponse>> denied = guard(admin);
        if (denied != null) return denied.toResponseEntity();

        return managedLocationService.importBatch(request, admin.getId()).toResponseEntity();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ManagedLocationResponse>> rename(@PathVariable int id, @Valid @RequestBody ManagedLocationRenameRequest request) {
        Admin admin = adminSecurityService.getCurrentAdmin();
        ApiResponse<ManagedLocationResponse> denied = guard(admin);
        if (denied != null) return denied.toResponseEntity();

        return managedLocationService.updateName(id, request.getName()).toResponseEntity();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable int id) {
        Admin admin = adminSecurityService.getCurrentAdmin();
        ApiResponse<Void> denied = guard(admin);
        if (denied != null) return denied.toResponseEntity();

        return managedLocationService.delete(id).toResponseEntity();
    }
}
