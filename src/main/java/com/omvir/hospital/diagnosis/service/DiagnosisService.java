package com.omvir.hospital.diagnosis.service;

import com.omvir.hospital.diagnosis.mapper.DiagnosisMapper;
import com.omvir.hospital.diagnosis.dto.request.DiagnosisRequest;
import com.omvir.hospital.diagnosis.dto.response.DiagnosisView;
import com.omvir.hospital.medicalrecord.service.ClinicalAccess;
import com.omvir.hospital.consultation.entity.Consultation;
import com.omvir.hospital.diagnosis.entity.Diagnosis;
import com.omvir.hospital.diagnosis.repository.DiagnosisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import com.omvir.hospital.medicalrecord.service.ClinicalLookup;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Transactional
public class DiagnosisService {
    private final DiagnosisMapper mapper;
    private final DiagnosisRepository diagnoses;
    private final ClinicalAccess access;
    private final ClinicalLookup lookup;

    public DiagnosisView diagnosis(DiagnosisRequest r) {
        Consultation c = lookup.doctorConsultation(r.consultationId(), "CREATE_DIAGNOSIS");
        Diagnosis d = mapper.toEntity(r, c);
        d.setDiagnosedAt(LocalDateTime.now());
        d.setCreatedAt(LocalDateTime.now()); d.setUpdatedAt(LocalDateTime.now()); d = diagnoses.save(d);
        return mapper.toResponse(d);
    }

    public List<DiagnosisView> diagnoses(Long patientId) {
        access.read(patientId, "READ_DIAGNOSES");
        return diagnoses.findByPatientIdOrderByDiagnosedAtDesc(patientId).stream()
                .map(mapper::toResponse).toList();
    }
}
