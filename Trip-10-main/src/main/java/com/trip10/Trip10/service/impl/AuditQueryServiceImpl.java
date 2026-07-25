package com.trip10.Trip10.service.impl;

import com.trip10.Trip10.dto.AuditLogResponse;
import com.trip10.Trip10.entity.AuditEntityType;
import com.trip10.Trip10.entity.AuditLog;
import com.trip10.Trip10.repos.AuditLogRepo;
import com.trip10.Trip10.service.AuditQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditQueryServiceImpl implements AuditQueryService {

    private final AuditLogRepo auditLogRepo;

    @Autowired
    public AuditQueryServiceImpl(AuditLogRepo auditLogRepo) {
        this.auditLogRepo = auditLogRepo;
    }

    private AuditLogResponse toResponse(AuditLog log) {
        AuditLogResponse r = new AuditLogResponse();
        r.setId(log.getId());
        r.setEntityType(log.getEntityType() != null ? log.getEntityType().name() : null);
        r.setEntityId(log.getEntityId());
        r.setAction(log.getAction() != null ? log.getAction().name() : null);
        r.setActorType(log.getActorType() != null ? log.getActorType().name() : null);
        r.setActorId(log.getActorId());
        r.setActorLabel(log.getActorLabel());
        r.setCustomerId(log.getCustomerId());
        r.setChanges(log.getChanges());
        r.setCreatedAt(log.getCreatedAt());
        return r;
    }

    @Override
    public List<AuditLogResponse> findByCustomer(int customerId) {
        return auditLogRepo.findByCustomerIdOrderByIdDesc(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AuditLogResponse> findByEntity(AuditEntityType entityType, int entityId) {
        return auditLogRepo.findByEntityTypeAndEntityIdOrderByIdDesc(entityType, entityId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
