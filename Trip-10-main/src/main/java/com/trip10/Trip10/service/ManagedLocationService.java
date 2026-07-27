package com.trip10.Trip10.service;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.CustomerLocationResponse;
import com.trip10.Trip10.dto.ManagedLocationImportRequest;
import com.trip10.Trip10.dto.ManagedLocationResponse;

import java.util.List;

public interface ManagedLocationService {

    List<ManagedLocationResponse> findAll(Integer categoryId);

    ApiResponse<List<ManagedLocationResponse>> importBatch(ManagedLocationImportRequest request, int adminId);

    ApiResponse<ManagedLocationResponse> updateName(int id, String name);

    ApiResponse<Void> delete(int id);

    /** Shared/curated locations (optionally filtered by category + search) plus this customer's own private ones. */
    List<CustomerLocationResponse> findVisibleToCustomer(int customerId, Integer categoryId, String search);
}
