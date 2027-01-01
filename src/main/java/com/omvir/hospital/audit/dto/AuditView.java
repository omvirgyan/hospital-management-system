package com.omvir.hospital.audit.dto;

import java.time.Instant;

public record AuditView(Long id, Long userId, String actorName, String actorEmail,
                        Long patientId, String action, Instant occurredAt) {}
