package com.trip10.Trip10.service;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ScheduledChildTripRequest;
import com.trip10.Trip10.dto.ScheduledChildTripResponse;

import java.util.List;

public interface ScheduledChildTripService {

    ApiResponse<List<ScheduledChildTripResponse>> findAllByCustomer(int customerId);

    ApiResponse<ScheduledChildTripResponse> findById(int id, int customerId);

    /**
     * @param createdByAdminId null for self-service creation, the acting admin's
     *                         id when created on a customer's behalf
     */
    ApiResponse<ScheduledChildTripResponse> create(int customerId, ScheduledChildTripRequest request, Integer createdByAdminId);

    ApiResponse<ScheduledChildTripResponse> update(int id, int customerId, ScheduledChildTripRequest request);

    ApiResponse<Void> cancel(int id, int customerId);
}
