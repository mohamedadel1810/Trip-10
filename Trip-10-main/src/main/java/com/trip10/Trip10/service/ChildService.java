package com.trip10.Trip10.service;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ChildRequest;
import com.trip10.Trip10.dto.ChildResponse;

import java.util.List;

public interface ChildService {

    ApiResponse<List<ChildResponse>> findAllByCustomer(int customerId);

    ApiResponse<ChildResponse> findById(int id, int customerId);

    ApiResponse<ChildResponse> create(int customerId, ChildRequest request);

    ApiResponse<ChildResponse> update(int id, int customerId, ChildRequest request);

    ApiResponse<Void> delete(int id, int customerId);
}
