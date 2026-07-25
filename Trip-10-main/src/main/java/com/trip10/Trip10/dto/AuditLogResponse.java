package com.trip10.Trip10.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    private int id;
    private String entityType;
    private int entityId;
    private String action;
    private String actorType;
    private int actorId;
    private String actorLabel;
    private Integer customerId;
    private String changes;
    private LocalDateTime createdAt;
}
