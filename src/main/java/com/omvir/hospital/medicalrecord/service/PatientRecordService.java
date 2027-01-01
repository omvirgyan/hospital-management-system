package com.omvir.hospital.medicalrecord.service;
import org.springframework.stereotype.Service;
import com.omvir.hospital.medicalrecord.dto.request.ConditionRequest;
import com.omvir.hospital.medicalrecord.dto.response.ConditionView;
import com.omvir.hospital.medicalrecord.dto.request.AllergyRequest;
import com.omvir.hospital.medicalrecord.dto.response.AllergyView;
import com.omvir.hospital.medicalrecord.dto.request.HistoryRequest;
import com.omvir.hospital.medicalrecord.dto.response.HistoryView;
import com.omvir.hospital.medicalrecord.dto.request.VaccinationRequest;
import com.omvir.hospital.medicalrecord.dto.response.VaccinationView;
import com.omvir.hospital.medicalrecord.service.ClinicalAccess;

import com.omvir.hospital.medicalrecord.mapper.PatientRecordMapper;
import com.omvir.hospital.common.CurrentUser;
import com.omvir.hospital.medicalrecord.entity.*;
import com.omvir.hospital.medicalrecord.repository.*;
import com.omvir.hospital.patient.entity.PatientProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service  @RequiredArgsConstructor
public class PatientRecordService {
    private final PatientRecordMapper mapper;
    private final PatientConditionRepository conditions;
    private final PatientAllergyRepository allergies;
    private final MedicalHistoryRepository histories;
    private final VaccinationRepository vaccinations;
    private final ClinicalAccess access;
    private final CurrentUser current;

     @PreAuthorize("hasRole('DOCTOR')") @Transactional
    public ConditionView condition(Long patientId, ConditionRequest r) {
        PatientProfile p = access.doctorWrite(patientId, "CREATE_CONDITION");
        PatientCondition c = mapper.toEntity(r, p, current.get()); c.setCreatedAt(LocalDateTime.now()); c.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(conditions.save(c));
    }
     @Transactional
    public List<ConditionView> conditions(Long patientId) {
        access.read(patientId, "READ_CONDITIONS");
        return conditions.findByPatientIdOrderByCreatedAtDesc(patientId).stream().map(mapper::toResponse).toList();
    }

     @PreAuthorize("hasRole('DOCTOR')") @Transactional
    public AllergyView allergy(Long patientId, AllergyRequest r) {
        PatientProfile p = access.doctorWrite(patientId, "CREATE_ALLERGY");
        PatientAllergy a = mapper.toEntity(r, p, current.get());
        a.setCreatedAt(LocalDateTime.now()); a.setUpdatedAt(LocalDateTime.now()); return mapper.toResponse(allergies.save(a));
    }
     @Transactional
    public List<AllergyView> allergies(Long patientId) {
        access.read(patientId, "READ_ALLERGIES");
        return allergies.findByPatientIdOrderByCreatedAtDesc(patientId).stream().map(mapper::toResponse).toList();
    }

     @PreAuthorize("hasRole('DOCTOR')") @Transactional
    public HistoryView history(Long patientId, HistoryRequest r) {
        PatientProfile p = access.doctorWrite(patientId, "CREATE_MEDICAL_HISTORY");
        MedicalHistory h = mapper.toEntity(r, p, current.get()); h.setCreatedAt(LocalDateTime.now()); h.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(histories.save(h));
    }
     @Transactional
    public List<HistoryView> history(Long patientId) {
        access.read(patientId, "READ_MEDICAL_HISTORY");
        return histories.findByPatientIdOrderByCreatedAtDesc(patientId).stream().map(mapper::toResponse).toList();
    }

     @PreAuthorize("hasRole('DOCTOR')") @Transactional
    public VaccinationView vaccination(Long patientId, VaccinationRequest r) {
        PatientProfile p = access.doctorWrite(patientId, "CREATE_VACCINATION");
        Vaccination v = mapper.toEntity(r, p, current.get()); v.setCreatedAt(LocalDateTime.now()); v.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(vaccinations.save(v));
    }
     @Transactional
    public List<VaccinationView> vaccinations(Long patientId) {
        access.read(patientId, "READ_VACCINATIONS");
        return vaccinations.findByPatientIdOrderByCreatedAtDesc(patientId).stream().map(mapper::toResponse).toList();
    }

}
