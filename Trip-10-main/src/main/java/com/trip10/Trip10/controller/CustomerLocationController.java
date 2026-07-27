package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.CustomerLocationResponse;
import com.trip10.Trip10.dto.LocationCategoryResponse;
import com.trip10.Trip10.service.LocationCategoryService;
import com.trip10.Trip10.service.ManagedLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Mobile-facing location lookup for pickup/destination selection — the
 * shared admin-curated pick-list plus the customer's own previously-used
 * private spots (see ManagedLocation's class doc for the two-kind model).
 */
@RestController
@RequestMapping("/api/customer/location")
public class CustomerLocationController {

    private final ManagedLocationService managedLocationService;
    private final LocationCategoryService locationCategoryService;

    @Autowired
    public CustomerLocationController(ManagedLocationService managedLocationService, LocationCategoryService locationCategoryService) {
        this.managedLocationService = managedLocationService;
        this.locationCategoryService = locationCategoryService;
    }

    private int currentCustomerId(Authentication authentication) {
        return Integer.parseInt(authentication.getName());
    }

    /** e.g. GET /api/customer/location?categoryId=1&search=nasr */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CustomerLocationResponse>>> getAll(
            Authentication authentication,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String search) {
        List<CustomerLocationResponse> locations =
                managedLocationService.findVisibleToCustomer(currentCustomerId(authentication), categoryId, search);
        return ApiResponse.success("locations fetched successfully", locations).toResponseEntity();
    }

    @GetMapping("/category")
    public ResponseEntity<ApiResponse<List<LocationCategoryResponse>>> getCategories() {
        return ApiResponse.success("categories fetched successfully", locationCategoryService.findAll()).toResponseEntity();
    }
}
