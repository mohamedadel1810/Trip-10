package com.trip10.Trip10.service.impl;

import com.trip10.Trip10.dto.ApiResponse;
import com.trip10.Trip10.dto.ChildRequest;
import com.trip10.Trip10.dto.ChildResponse;
import com.trip10.Trip10.entity.AuditAction;
import com.trip10.Trip10.entity.AuditEntityType;
import com.trip10.Trip10.entity.Child;
import com.trip10.Trip10.repos.ChildRepo;
import com.trip10.Trip10.service.AuditService;
import com.trip10.Trip10.service.ChildService;
import com.trip10.Trip10.util.AuditChanges;
import com.trip10.Trip10.util.PhoneUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChildServiceImpl implements ChildService {

    private final ChildRepo childRepo;
    private final AuditService auditService;

    @Autowired
    public ChildServiceImpl(ChildRepo childRepo, AuditService auditService) {
        this.childRepo = childRepo;
        this.auditService = auditService;
    }

    private ChildResponse toResponse(Child child) {
        ChildResponse r = new ChildResponse();
        r.setId(child.getId());
        r.setName(child.getName());
        r.setDateOfBirth(child.getDateOfBirth());
        r.setAge(calculateAge(child.getDateOfBirth()));
        r.setPhoneNumber(child.getPhoneNumber());
        return r;
    }

    /**
     * Age is always derived from the stored date of birth rather than persisted,
     * so it can never drift out of date as time passes.
     */
    private int calculateAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) return 0;
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    @Override
    public ApiResponse<List<ChildResponse>> findAllByCustomer(int customerId) {
        List<ChildResponse> children = childRepo.findByCustomerId(customerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ApiResponse.success("children fetched successfully", children);
    }

    @Override
    public ApiResponse<ChildResponse> findById(int id, int customerId) {
        return childRepo.findByIdAndCustomerId(id, customerId)
                .map(child -> ApiResponse.success("child fetched successfully", toResponse(child)))
                .orElse(ApiResponse.notFound("child not found: " + id));
    }

    @Override
    @Transactional
    public ApiResponse<ChildResponse> create(int customerId, ChildRequest request) {
        Child child = new Child();
        child.setCustomerId(customerId);
        child.setName(request.getName());
        child.setDateOfBirth(request.getDateOfBirth());
        child.setPhoneNumber(PhoneUtil.normalize(request.getPhoneNumber()));

        Child saved = childRepo.save(child);

        auditService.record(AuditEntityType.CHILD, saved.getId(), AuditAction.CREATE, customerId,
                AuditChanges.create()
                        .putInitial("name", saved.getName())
                        .putInitial("dateOfBirth", saved.getDateOfBirth())
                        .putInitial("phoneNumber", saved.getPhoneNumber()));

        return ApiResponse.created("child added successfully", toResponse(saved));
    }

    @Override
    @Transactional
    public ApiResponse<ChildResponse> update(int id, int customerId, ChildRequest request) {
        Child child = childRepo.findByIdAndCustomerId(id, customerId).orElse(null);
        if (child == null) return ApiResponse.notFound("child not found: " + id);

        AuditChanges changes = AuditChanges.create();

        if (request.getName() != null && !request.getName().isBlank()) {
            changes.put("name", child.getName(), request.getName());
            child.setName(request.getName());
        }
        if (request.getDateOfBirth() != null) {
            changes.put("dateOfBirth", child.getDateOfBirth(), request.getDateOfBirth());
            child.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()) {
            String normalized = PhoneUtil.normalize(request.getPhoneNumber());
            changes.put("phoneNumber", child.getPhoneNumber(), normalized);
            child.setPhoneNumber(normalized);
        }

        childRepo.save(child);

        if (!changes.isEmpty()) {
            auditService.record(AuditEntityType.CHILD, child.getId(), AuditAction.UPDATE, customerId, changes);
        }

        return ApiResponse.success("child updated successfully", toResponse(child));
    }

    @Override
    @Transactional
    public ApiResponse<Void> delete(int id, int customerId) {
        return childRepo.findByIdAndCustomerId(id, customerId)
                .map(child -> {
                    // Snapshot the record before it's gone — after deletion the
                    // audit row is the only remaining trace of what existed.
                    AuditChanges removed = AuditChanges.create()
                            .put("name", child.getName(), null)
                            .put("dateOfBirth", child.getDateOfBirth(), null)
                            .put("phoneNumber", child.getPhoneNumber(), null);

                    childRepo.delete(child);

                    auditService.record(AuditEntityType.CHILD, id, AuditAction.DELETE, customerId, removed);

                    return ApiResponse.<Void>success("child deleted successfully", null);
                })
                .orElse(ApiResponse.notFound("child not found: " + id));
    }
}
