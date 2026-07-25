package com.trip10.Trip10.service;

import com.trip10.Trip10.entity.AuditAction;
import com.trip10.Trip10.entity.AuditEntityType;
import com.trip10.Trip10.util.AuditChanges;

public interface AuditService {

    /**
     * Records a domain action against the currently authenticated actor.
     *
     * @param customerId which customer the action concerns (the child's parent
     *                   for CHILD entries), enabling a single per-customer timeline
     */
    void record(AuditEntityType entityType,
                int entityId,
                AuditAction action,
                Integer customerId,
                AuditChanges changes);
}
