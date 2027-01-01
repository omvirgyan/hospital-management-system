package com.omvir.hospital.audit.service;
import com.omvir.hospital.audit.entity.AuditLog;
import com.omvir.hospital.audit.repository.AuditRepository;

import com.omvir.hospital.common.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service @RequiredArgsConstructor
public class AuditService {
    private final AuditRepository audit;
    private final CurrentUser current;
    public void record(String action, Long patientId) {
        AuditLog event = new AuditLog();
        event.setUserId(current.get().getId());
        event.setPatientId(patientId);
        event.setAction(action);
        event.setOccurredAt(Instant.now());
        audit.save(event);
    }
}
