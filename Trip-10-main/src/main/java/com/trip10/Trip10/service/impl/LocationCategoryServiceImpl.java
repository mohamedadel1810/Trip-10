package com.trip10.Trip10.service.impl;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.LocationCategoryRequest;
import com.trip10.Trip10.dto.LocationCategoryResponse;
import com.trip10.Trip10.entity.LocationCategory;
import com.trip10.Trip10.repos.LocationCategoryRepo;
import com.trip10.Trip10.repos.ManagedLocationRepo;
import com.trip10.Trip10.service.LocationCategoryService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocationCategoryServiceImpl implements LocationCategoryService {

    private final LocationCategoryRepo locationCategoryRepo;
    private final ManagedLocationRepo managedLocationRepo;

    @Autowired
    public LocationCategoryServiceImpl(LocationCategoryRepo locationCategoryRepo, ManagedLocationRepo managedLocationRepo) {
        this.locationCategoryRepo = locationCategoryRepo;
        this.managedLocationRepo = managedLocationRepo;
    }

    private LocationCategoryResponse toResponse(LocationCategory category) {
        return new LocationCategoryResponse(category.getId(), category.getName(), category.getSearchTerm(), category.getPlaceType());
    }

    @Override
    public List<LocationCategoryResponse> findAll() {
        return locationCategoryRepo.findAllByOrderByNameAsc().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ApiResponse<LocationCategoryResponse> create(LocationCategoryRequest request) {
        if (locationCategoryRepo.findByNameIgnoreCase(request.getName()).isPresent()) {
            return ApiResponse.conflict("A category named '" + request.getName() + "' already exists");
        }

        LocationCategory category = new LocationCategory();
        category.setName(request.getName());
        category.setSearchTerm(request.getSearchTerm());
        category.setPlaceType(request.getPlaceType());
        category.setCreatedAt(LocalDateTime.now());

        return ApiResponse.created("Category created successfully", toResponse(locationCategoryRepo.save(category)));
    }

    @Override
    @Transactional
    public ApiResponse<LocationCategoryResponse> update(int id, LocationCategoryRequest request) {
        LocationCategory category = locationCategoryRepo.findById(id).orElse(null);
        if (category == null) return ApiResponse.notFound("Category not found: " + id);

        boolean nameTakenByAnother = locationCategoryRepo.findByNameIgnoreCase(request.getName())
                .filter(existing -> existing.getId() != id)
                .isPresent();
        if (nameTakenByAnother) {
            return ApiResponse.conflict("A category named '" + request.getName() + "' already exists");
        }

        category.setName(request.getName());
        category.setSearchTerm(request.getSearchTerm());
        category.setPlaceType(request.getPlaceType());

        return ApiResponse.success("Category updated successfully", toResponse(locationCategoryRepo.save(category)));
    }

    @Override
    @Transactional
    public ApiResponse<Void> delete(int id) {
        if (locationCategoryRepo.findById(id).isEmpty()) {
            return ApiResponse.notFound("Category not found: " + id);
        }
        if (managedLocationRepo.existsByCategoryId(id)) {
            return ApiResponse.conflict("Cannot delete a category that still has locations assigned to it");
        }
        locationCategoryRepo.deleteById(id);
        return ApiResponse.success("Category deleted successfully", null);
    }
}
