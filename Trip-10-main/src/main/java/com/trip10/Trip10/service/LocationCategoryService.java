package com.trip10.Trip10.service;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.LocationCategoryRequest;
import com.trip10.Trip10.dto.LocationCategoryResponse;

import java.util.List;

public interface LocationCategoryService {

    List<LocationCategoryResponse> findAll();

    ApiResponse<LocationCategoryResponse> create(LocationCategoryRequest request);

    ApiResponse<LocationCategoryResponse> update(int id, LocationCategoryRequest request);

    ApiResponse<Void> delete(int id);
}
