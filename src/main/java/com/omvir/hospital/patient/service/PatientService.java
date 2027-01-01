package com.omvir.hospital.patient.service;
import org.springframework.stereotype.Service;
import com.omvir.hospital.patient.dto.response.PatientView;
import com.omvir.hospital.patient.dto.request.UpdatePatientRequest;
import com.omvir.hospital.patient.repository.PatientRepository;

import com.omvir.hospital.patient.mapper.PatientMapper;
import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.medicalrecord.service.ClinicalAccess;
import com.omvir.hospital.doctor.repository.DoctorProfileRepository;
import com.omvir.hospital.patient.dto.response.PatientDirectoryView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.omvir.hospital.patient.entity.PatientProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalDate;
import com.omvir.hospital.patient.enums.PatientStatus;

@Service  @RequiredArgsConstructor
public class PatientService {
    private final PatientMapper mapper;
    private final PatientRepository patients;
    private final CurrentUser current;
    private final DoctorProfileRepository doctors;
    private final ClinicalAccess clinicalAccess;

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional(readOnly = true)
    public Page<PatientDirectoryView> directory(String search, PatientStatus status, LocalDate from, LocalDate to, Pageable page) {
        if (from != null && to != null && to.isBefore(from))
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DATE_RANGE", "End date must follow start date");
        return patients.searchDirectory(search.trim(), status, from == null ? null : from.atStartOfDay(),
                to == null ? null : to.plusDays(1).atStartOfDay(), page).map(this::directoryView);
    }

    @PreAuthorize("hasRole('HOSPITAL_ADMIN')") @Transactional(readOnly = true)
    public PatientDirectoryView directoryPatient(Long id) { return directoryView(patient(id)); }

    private PatientDirectoryView directoryView(PatientProfile p) {
        return new PatientDirectoryView(p.getId(), p.getPatientNumber(), p.getFirstName(),
                p.getLastName(), p.getStatus(), p.getCreatedAt());
    }
    
    public PatientView get(Long id) {
        PatientProfile p = clinicalAccess.read(id, "READ_PATIENT_PROFILE");
        return mapper.toResponse(p);
    }
     @Transactional
    public PatientView update(Long id, UpdatePatientRequest r) {
        PatientProfile p = patient(id); requireOwner(p);
        mapper.update(r, p);
        p.setUpdatedAt(LocalDateTime.now()); return mapper.toResponse(p);
    }
    private void requireOwner(PatientProfile p) {
        var user = current.get();
        if (!p.getUser().getId().equals(user.getId()))
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "Patient profile belongs to another user");
    }
    private PatientProfile patient(Long id) { return patients.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Patient not found")); }
}
