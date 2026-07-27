package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.LocationCategoryRequest;
import com.trip10.Trip10.dto.LocationCategoryResponse;
import com.trip10.Trip10.entity.Admin;
import com.trip10.Trip10.service.LocationCategoryService;
import com.trip10.Trip10.service.PermissionCheckService;
import com.trip10.Trip10.service.adminservice.AdminSecurityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/locationCategory")
public class AdminLocationCategoryController {

    private final LocationCategoryService locationCategoryService;
    private final AdminSecurityService adminSecurityService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public AdminLocationCategoryController(LocationCategoryService locationCategoryService,
                                            AdminSecurityService adminSecurityService,
                                            PermissionCheckService permissionCheckService) {
        this.locationCategoryService = locationCategoryService;
        this.adminSecurityService = adminSecurityService;
        this.permissionCheckService = permissionCheckService;
    }

    private <T> ApiResponse<T> guard() {
        Admin admin = adminSecurityService.getCurrentAdmin();
        if (!permissionCheckService.canManageMasterData(admin)) {
            return ApiResponse.forbidden("Admin cannot manage master data");
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LocationCategoryResponse>>> getAll() {
        ApiResponse<List<LocationCategoryResponse>> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return ApiResponse.success("categories fetched successfully", locationCategoryService.findAll()).toResponseEntity();
    }

    @PostMapping
    public ResponseEntity<ApiResponse<LocationCategoryResponse>> create(@Valid @RequestBody LocationCategoryRequest request) {
        ApiResponse<LocationCategoryResponse> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return locationCategoryService.create(request).toResponseEntity();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<LocationCategoryResponse>> update(@PathVariable int id, @Valid @RequestBody LocationCategoryRequest request) {
        ApiResponse<LocationCategoryResponse> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return locationCategoryService.update(id, request).toResponseEntity();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable int id) {
        ApiResponse<Void> denied = guard();
        if (denied != null) return denied.toResponseEntity();

        return locationCategoryService.delete(id).toResponseEntity();
    }
}
