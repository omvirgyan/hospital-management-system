package com.omvir.hospital.audit.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Entity @Table(name = "audit_log", indexes = @Index(name = "idx_audit_user_time", columnList = "user_id,occurred_at")) @Getter @Setter
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "patient_id") private Long patientId;
    @Column(nullable = false) private String action;
    @Column(name = "occurred_at", nullable = false) private Instant occurredAt;
}
