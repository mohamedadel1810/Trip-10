package com.trip10.Trip10.service.impl;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.CustomerLocationResponse;
import com.trip10.Trip10.dto.ManagedLocationImportRequest;
import com.trip10.Trip10.dto.ManagedLocationRequest;
import com.trip10.Trip10.dto.ManagedLocationResponse;
import com.trip10.Trip10.entity.Admin;
import com.trip10.Trip10.entity.LocationCategory;
import com.trip10.Trip10.entity.ManagedLocation;
import com.trip10.Trip10.repos.AdminRepo;
import com.trip10.Trip10.repos.LocationCategoryRepo;
import com.trip10.Trip10.repos.ManagedLocationRepo;
import com.trip10.Trip10.service.ManagedLocationService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ManagedLocationServiceImpl implements ManagedLocationService {

    private final ManagedLocationRepo managedLocationRepo;
    private final AdminRepo adminRepo;
    private final LocationCategoryRepo locationCategoryRepo;

    @Autowired
    public ManagedLocationServiceImpl(ManagedLocationRepo managedLocationRepo, AdminRepo adminRepo, LocationCategoryRepo locationCategoryRepo) {
        this.managedLocationRepo = managedLocationRepo;
        this.adminRepo = adminRepo;
        this.locationCategoryRepo = locationCategoryRepo;
    }

    private String categoryName(Integer categoryId) {
        if (categoryId == null) return null;
        return locationCategoryRepo.findById(categoryId).map(LocationCategory::getName).orElse(null);
    }

    private ManagedLocationResponse toResponse(ManagedLocation location) {
        ManagedLocationResponse r = new ManagedLocationResponse();
        r.setId(location.getId());
        r.setCreatedByAdminId(location.getCreatedByAdminId());
        r.setCreatedByAdminName(location.getCreatedByAdminId() == null ? null
                : adminRepo.findById(location.getCreatedByAdminId()).map(Admin::getName).orElse(null));
        r.setCategoryId(location.getCategoryId());
        r.setCategoryName(categoryName(location.getCategoryId()));
        r.setName(location.getName());
        r.setLat(location.getLat());
        r.setLng(location.getLng());
        r.setArea(location.getArea());
        r.setGooglePlaceId(location.getGooglePlaceId());
        r.setCreatedAt(location.getCreatedAt());
        return r;
    }

    private CustomerLocationResponse toCustomerResponse(ManagedLocation location) {
        return new CustomerLocationResponse(
                location.getId(),
                location.getCategoryId(),
                categoryName(location.getCategoryId()),
                location.getName(),
                location.getLat(),
                location.getLng(),
                location.getArea(),
                location.getCustomerId() != null
        );
    }

    @Override
    public List<ManagedLocationResponse> findAll(Integer categoryId) {
        List<ManagedLocation> locations = categoryId != null
                ? managedLocationRepo.findByCategoryIdAndCustomerIdIsNullOrderByNameAsc(categoryId)
                : managedLocationRepo.findByCustomerIdIsNullOrderByNameAsc();
        return locations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<CustomerLocationResponse> findVisibleToCustomer(int customerId, Integer categoryId, String search) {
        List<ManagedLocation> shared;
        if (categoryId != null && search != null && !search.isBlank()) {
            shared = managedLocationRepo.findByCategoryIdAndCustomerIdIsNullAndNameContainingIgnoreCaseOrderByNameAsc(categoryId, search);
        } else if (categoryId != null) {
            shared = managedLocationRepo.findByCategoryIdAndCustomerIdIsNullOrderByNameAsc(categoryId);
        } else if (search != null && !search.isBlank()) {
            shared = managedLocationRepo.findByCustomerIdIsNullAndNameContainingIgnoreCaseOrderByNameAsc(search);
        } else {
            shared = managedLocationRepo.findByCustomerIdIsNullOrderByNameAsc();
        }

        // The customer's own previously-used spots are always included, regardless of
        // the category filter — they have no category of their own to filter by.
        List<ManagedLocation> mine = (search != null && !search.isBlank())
                ? managedLocationRepo.findByCustomerIdAndNameContainingIgnoreCaseOrderByIdDesc(customerId, search)
                : managedLocationRepo.findByCustomerIdOrderByIdDesc(customerId);

        List<CustomerLocationResponse> result = new ArrayList<>();
        shared.forEach(l -> result.add(toCustomerResponse(l)));
        mine.forEach(l -> result.add(toCustomerResponse(l)));
        return result;
    }

    @Override
    @Transactional
    public ApiResponse<List<ManagedLocationResponse>> importBatch(ManagedLocationImportRequest request, int adminId) {
        List<ManagedLocationResponse> saved = new ArrayList<>();
        int skipped = 0;

        for (ManagedLocationRequest item : request.getLocations()) {
            // A Places-sourced googlePlaceId is the reliable de-dup key — the same
            // physical place must never be importable twice.
            if (item.getGooglePlaceId() != null && managedLocationRepo.existsByGooglePlaceId(item.getGooglePlaceId())) {
                skipped++;
                continue;
            }
            saved.add(saveOne(request.getCategoryId(), item, adminId));
        }

        String message = saved.size() + " location(s) imported successfully";
        if (skipped > 0) {
            message += " (" + skipped + " already added, skipped)";
        }
        return ApiResponse.created(message, saved);
    }

    private ManagedLocationResponse saveOne(int categoryId, ManagedLocationRequest item, int adminId) {
        ManagedLocation location = new ManagedLocation();
        location.setCreatedByAdminId(adminId);
        location.setCategoryId(categoryId);
        location.setName(item.getName());
        location.setLat(item.getLat());
        location.setLng(item.getLng());
        location.setArea(item.getArea());
        location.setGooglePlaceId(item.getGooglePlaceId());
        location.setCreatedAt(LocalDateTime.now());
        return toResponse(managedLocationRepo.save(location));
    }

    @Override
    @Transactional
    public ApiResponse<ManagedLocationResponse> updateName(int id, String name) {
        ManagedLocation location = managedLocationRepo.findById(id).orElse(null);
        if (location == null) return ApiResponse.notFound("Location not found: " + id);

        location.setName(name);
        return ApiResponse.success("Location updated successfully", toResponse(managedLocationRepo.save(location)));
    }

    @Override
    @Transactional
    public ApiResponse<Void> delete(int id) {
        return managedLocationRepo.findById(id)
                .map(location -> {
                    managedLocationRepo.delete(location);
                    return ApiResponse.<Void>success("Location deleted successfully", null);
                })
                .orElse(ApiResponse.notFound("Location not found: " + id));
    }
}
