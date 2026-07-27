package com.trip10.Trip10.service;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.CreateSubDriverRequest;
import com.trip10.Trip10.dto.DriverRequest;
import com.trip10.Trip10.dto.DriverResponse;
import com.trip10.Trip10.dto.UpdateUserRequest;

import java.util.List;

public interface DriverService {

List<DriverResponse> findAll();

ApiResponse<DriverResponse> findById(int id);

ApiResponse<DriverResponse> create(DriverRequest request);

ApiResponse<DriverResponse> verifyDriver(int driverID);
ApiResponse<String> sendOtp(String phoneNumber);


ApiResponse<DriverResponse>verifyOtp(String phoneNumber, String otp);

ApiResponse<DriverResponse> login(DriverRequest request);

ApiResponse<DriverResponse> update(int id, UpdateUserRequest request);
ApiResponse<DriverResponse> updateSelf(int id, UpdateUserRequest request);
ApiResponse<Void> deleteById(int id);
ApiResponse<Void> deleteSelf(int id);

/** Creates a driver account under a COMPANY_DRIVER parent. Rejects if the parent isn't a COMPANY_DRIVER or is itself a sub-driver. */
ApiResponse<DriverResponse> createSubDriver(int parentId, CreateSubDriverRequest request);

/** Sub-drivers belonging to the given parent (empty if the parent has none or isn't a COMPANY_DRIVER). */
ApiResponse<List<DriverResponse>> findSubDrivers(int parentId);

/** Detaches a sub-driver from its parent — demotes it to INDIVIDUAL_DRIVER and resets it to PENDING (must be re-verified). Ownership-checked. */
ApiResponse<Void> removeSubDriver(int parentId, int subDriverId);
}

//
//ApiResponse<DriverResponse> updateDoc(int id, DriverRequest request);
//}
