package com.trip10.Trip10.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false)
    private AuditEntityType entityType;

    @Column(name = "entity_id", nullable = false)
    private int entityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false)
    private AuditAction action;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_type", nullable = false)
    private ActorType actorType;

    /** 0 when the actor is SYSTEM (unauthenticated, e.g. self-registration). */
    @Column(name = "actor_id")
    private int actorId;

    /**
     * Email/name of the actor captured at the time of the action, so history
     * stays readable even if that account is later renamed or deleted.
     */
    @Column(name = "actor_label")
    private String actorLabel;

    /**
     * Which customer this action concerns — denormalized (a CHILD row carries
     * its parent customer's id) so one indexed query returns a customer's full
     * timeline including their children.
     */
    @Column(name = "customer_id")
    private Integer customerId;

    /** JSON of only the fields that changed: {"field":{"before":..,"after":..}}. */
    @Lob
    @Column(name = "changes", columnDefinition = "TEXT")
    private String changes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
