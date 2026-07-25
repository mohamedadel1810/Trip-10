package com.trip10.Trip10.service.impl;

import com.trip10.Trip10.entity.*;
import com.trip10.Trip10.repos.AdminRepo;
import com.trip10.Trip10.repos.AuditLogRepo;
import com.trip10.Trip10.repos.CustomerRepo;
import com.trip10.Trip10.repos.DriverRepo;
import com.trip10.Trip10.service.AuditService;
import com.trip10.Trip10.util.AuditChanges;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepo auditLogRepo;
    private final AdminRepo adminRepo;
    private final CustomerRepo customerRepo;
    private final DriverRepo driverRepo;
    private final ObjectMapper objectMapper;

    @Autowired
    public AuditServiceImpl(AuditLogRepo auditLogRepo,
                             AdminRepo adminRepo,
                             CustomerRepo customerRepo,
                             DriverRepo driverRepo,
                             ObjectMapper objectMapper) {
        this.auditLogRepo = auditLogRepo;
        this.adminRepo = adminRepo;
        this.customerRepo = customerRepo;
        this.driverRepo = driverRepo;
        this.objectMapper = objectMapper;
    }

    @Override
    public void record(AuditEntityType entityType,
                       int entityId,
                       AuditAction action,
                       Integer customerId,
                       AuditChanges changes) {

        AuditLog log = new AuditLog();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setCustomerId(customerId);
        log.setChanges(changes == null || changes.isEmpty()
                ? null
                : objectMapper.writeValueAsString(changes.asMap()));
        log.setCreatedAt(LocalDateTime.now());

        applyActor(log);

        // Deliberately NOT wrapped in try/catch: the audit row is written inside
        // the caller's transaction, so a failed audit rolls the action back too.
        // An audit trail that can silently lose entries isn't an audit trail.
        auditLogRepo.save(log);
    }

    /**
     * Resolves who is acting from the security context. The JWT subject differs
     * per role — ADMIN carries an email, DRIVER/CUSTOMER carry their numeric id —
     * so the role is read from the granted authority first, then the subject is
     * interpreted accordingly and a display label looked up.
     */
    private void applyActor(AuditLog log) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            log.setActorType(ActorType.SYSTEM);
            log.setActorId(0);
            log.setActorLabel("anonymous");
            return;
        }

        Set<String> authorities = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        String subject = auth.getName();

        if (authorities.contains("ROLE_ADMIN")) {
            log.setActorType(ActorType.ADMIN);
            adminRepo.findAdminByEmail(subject).ifPresentOrElse(
                    admin -> {
                        log.setActorId(admin.getId());
                        log.setActorLabel(admin.getEmail());
                    },
                    () -> log.setActorLabel(subject)
            );
            return;
        }

        if (authorities.contains("ROLE_CUSTOMER")) {
            log.setActorType(ActorType.CUSTOMER);
            int id = parseId(subject);
            log.setActorId(id);
            customerRepo.findById(id).ifPresentOrElse(
                    customer -> log.setActorLabel(customer.getEmail()),
                    () -> log.setActorLabel(subject)
            );
            return;
        }

        if (authorities.contains("ROLE_DRIVER")) {
            log.setActorType(ActorType.DRIVER);
            int id = parseId(subject);
            log.setActorId(id);
            driverRepo.findById(id).ifPresentOrElse(
                    driver -> log.setActorLabel(driver.getEmail()),
                    () -> log.setActorLabel(subject)
            );
            return;
        }

        log.setActorType(ActorType.SYSTEM);
        log.setActorId(0);
        log.setActorLabel(subject);
    }

    private int parseId(String subject) {
        try {
            return Integer.parseInt(subject);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
