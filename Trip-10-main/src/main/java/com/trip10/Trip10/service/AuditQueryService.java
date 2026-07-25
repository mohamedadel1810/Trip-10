package com.trip10.Trip10.service;

import com.trip10.Trip10.dto.AuditLogResponse;
import com.trip10.Trip10.entity.AuditEntityType;

import java.util.List;

public interface AuditQueryService {

    /** Full timeline for a customer, including actions on their children. */
    List<AuditLogResponse> findByCustomer(int customerId);

    /** History of one specific record. */
    List<AuditLogResponse> findByEntity(AuditEntityType entityType, int entityId);
}
