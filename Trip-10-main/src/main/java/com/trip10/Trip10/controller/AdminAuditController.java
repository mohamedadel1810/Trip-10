package com.trip10.Trip10.controller;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.AuditLogResponse;
import com.trip10.Trip10.entity.AuditEntityType;
import com.trip10.Trip10.service.AuditQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/audit")
public class AdminAuditController {

    private final AuditQueryService auditQueryService;

    @Autowired
    public AdminAuditController(AuditQueryService auditQueryService) {
        this.auditQueryService = auditQueryService;
    }

    /** Everything that ever happened to this customer, including their children. */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getCustomerHistory(@PathVariable int customerId) {
        return ApiResponse.success("customer history fetched",
                auditQueryService.findByCustomer(customerId)).toResponseEntity();
    }

    /** History of a single child record. */
    @GetMapping("/child/{childId}")
    public ResponseEntity<ApiResponse<List<AuditLogResponse>>> getChildHistory(@PathVariable int childId) {
        return ApiResponse.success("child history fetched",
                auditQueryService.findByEntity(AuditEntityType.CHILD, childId)).toResponseEntity();
    }
}
