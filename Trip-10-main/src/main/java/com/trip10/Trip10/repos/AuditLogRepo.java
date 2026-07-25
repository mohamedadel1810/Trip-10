package com.trip10.Trip10.repos;

import com.trip10.Trip10.entity.AuditEntityType;
import com.trip10.Trip10.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepo extends JpaRepository<AuditLog, Integer> {

    /** Full timeline for a customer, including actions on their children. */
    List<AuditLog> findByCustomerIdOrderByIdDesc(int customerId);

    /** History of one specific record. */
    List<AuditLog> findByEntityTypeAndEntityIdOrderByIdDesc(AuditEntityType entityType, int entityId);
}
