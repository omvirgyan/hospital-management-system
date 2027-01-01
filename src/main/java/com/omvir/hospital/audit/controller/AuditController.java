package com.omvir.hospital.audit.controller;

import com.omvir.hospital.audit.dto.AuditView;
import com.omvir.hospital.audit.entity.AuditLog;
import com.omvir.hospital.audit.repository.AuditRepository;
import com.omvir.hospital.auth.repository.UserRepository;
import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.admin.repository.AdminProfileRepository;
import com.omvir.hospital.doctor.repository.DoctorProfileRepository;
import com.omvir.hospital.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;

@RestController @RequiredArgsConstructor @RequestMapping("/api/v1/admin/audit-logs")
@PreAuthorize("hasRole('HOSPITAL_ADMIN')")
public class AuditController {
    private final AuditRepository audit;
    private final UserRepository users;
    private final AdminProfileRepository admins;
    private final DoctorProfileRepository doctors;
    private final PatientRepository patients;
    @Value("${app.hospital.zone-id:Asia/Kolkata}") private String hospitalZone;

    @GetMapping @Transactional(readOnly = true)
    public Page<AuditView> list(@RequestParam(defaultValue = "") String search,
                                @RequestParam(defaultValue = "") String category,
                                @RequestParam(required = false) LocalDate from,
                                @RequestParam(required = false) LocalDate to,
                                @PageableDefault(sort = "occurredAt", direction = Sort.Direction.DESC) Pageable page) {
        if (from != null && to != null && to.isBefore(from))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must follow start date");
        ZoneId zone = ZoneId.of(hospitalZone);
        Page<AuditLog> logs = audit.search(search.trim(), category.trim(), from == null ? null : from.atStartOfDay(zone).toInstant(),
                to == null ? null : to.plusDays(1).atStartOfDay(zone).toInstant(), page);
        return logs.map(log -> {
            User actor = users.findById(log.getUserId()).orElse(null);
            String name = actor == null ? "Unknown account" : switch (actor.getRole()) {
                case HOSPITAL_ADMIN -> admins.findByUserId(actor.getId())
                        .map(p -> p.getFirstName() + " " + p.getLastName()).orElse(actor.getEmail());
                case DOCTOR -> doctors.findByUserId(actor.getId())
                        .map(p -> "Dr. " + p.getFirstName() + " " + p.getLastName()).orElse(actor.getEmail());
                case PATIENT -> patients.findByUserId(actor.getId())
                        .map(p -> p.getFirstName() + " " + p.getLastName()).orElse(actor.getEmail());
            };
            return new AuditView(log.getId(), log.getUserId(), name,
                    actor == null ? "Unknown account" : actor.getEmail(),
                    log.getPatientId(), log.getAction(), log.getOccurredAt());
        });
    }
}
