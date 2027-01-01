package com.omvir.hospital.medicalrecord.service;

import com.omvir.hospital.appointment.repository.AppointmentRepository;
import com.omvir.hospital.audit.entity.AuditLog;
import com.omvir.hospital.audit.repository.AuditRepository;
import com.omvir.hospital.auth.entity.User;
import com.omvir.hospital.common.*;
import com.omvir.hospital.doctor.repository.DoctorProfileRepository;
import com.omvir.hospital.patient.entity.PatientProfile;
import com.omvir.hospital.auth.enums.*;
import com.omvir.hospital.doctor.enums.*;
import com.omvir.hospital.appointment.enums.*;
import com.omvir.hospital.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.Set;

@Service @RequiredArgsConstructor
public class ClinicalAccess {
    private final CurrentUser current;
    private final PatientRepository patients;
    private final DoctorProfileRepository doctors;
    private final AppointmentRepository appointments;
    private final AuditRepository audit;

    @Transactional
    public PatientProfile read(Long patientId, String action) {
        PatientProfile patient = patient(patientId);
        User actor = current.get();
        if (actor.getRole() == Role.PATIENT && patient.getUser().getId().equals(actor.getId())) {
            log(actor, patientId, action); return patient;
        }
        if (actor.getRole() == Role.DOCTOR && treating(actor, patientId)) {
            log(actor, patientId, action); return patient;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "CLINICAL_ACCESS_DENIED", "No clinical access to this patient");
    }

    @Transactional
    public PatientProfile doctorWrite(Long patientId, String action) {
        User actor = current.get();
        if (actor.getRole() != Role.DOCTOR || !treating(actor, patientId))
            throw new ApiException(HttpStatus.FORBIDDEN, "CLINICAL_ACCESS_DENIED", "No treating relationship");
        PatientProfile patient = patient(patientId);
        log(actor, patientId, action);
        return patient;
    }

    private boolean treating(User actor, Long patientId) {
        return doctors.findByUserId(actor.getId())
                .filter(d -> d.getStatus() == DoctorStatus.ACTIVE)
                .map(d -> appointments.existsByPatientIdAndDoctorIdAndStatusIn(patientId, d.getId(),
                        Set.of(AppointmentStatus.BOOKED, AppointmentStatus.CONFIRMED, AppointmentStatus.COMPLETED)))
                .orElse(false);
    }

    private PatientProfile patient(Long id) { return patients.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Patient not found")); }
    private void log(User actor, Long patientId, String action) {
        AuditLog entry = new AuditLog(); entry.setUserId(actor.getId()); entry.setPatientId(patientId);
        entry.setAction(action); entry.setOccurredAt(Instant.now()); audit.save(entry);
    }
}
