package com.omvir.hospital.prescription.service;

import com.omvir.hospital.prescription.mapper.PrescriptionMapper;
import com.omvir.hospital.prescription.dto.request.ItemRequest;
import com.omvir.hospital.prescription.dto.request.PrescriptionRequest;
import com.omvir.hospital.prescription.dto.response.PrescriptionView;
import com.omvir.hospital.medicalrecord.service.ClinicalAccess;
import com.omvir.hospital.consultation.entity.Consultation;
import com.omvir.hospital.prescription.entity.*;
import com.omvir.hospital.prescription.repository.PrescriptionRepository;
import com.omvir.hospital.prescription.repository.PrescriptionItemRepository;
import com.omvir.hospital.prescription.enums.*;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import com.omvir.hospital.medicalrecord.service.ClinicalLookup;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Transactional
public class PrescriptionService {
    private final PrescriptionMapper mapper;
    private final PrescriptionRepository prescriptions;
    private final PrescriptionItemRepository items;
    private final ClinicalAccess access;
    private final ClinicalLookup lookup;

    public PrescriptionView prescription(PrescriptionRequest r) {
        Consultation c = lookup.doctorConsultation(r.consultationId(), "CREATE_PRESCRIPTION");
        Prescription p = mapper.toEntity(r, c);
        p.setStatus(PrescriptionStatus.ACTIVE); p.setPrescribedAt(LocalDateTime.now());
        p.setCreatedAt(LocalDateTime.now()); p.setUpdatedAt(LocalDateTime.now()); p = prescriptions.save(p);
        List<PrescriptionItem> savedItems = new java.util.ArrayList<>();
        for (ItemRequest item : r.items()) {
            PrescriptionItem i = mapper.toItem(item, p);
            i.setCreatedAt(LocalDateTime.now()); i.setUpdatedAt(LocalDateTime.now()); savedItems.add(items.save(i));
        }
        return mapper.toResponse(p, savedItems);
    }

    public List<PrescriptionView> prescriptions(Long patientId) {
        access.read(patientId, "READ_PRESCRIPTIONS");
        return prescriptions.findByPatientIdOrderByPrescribedAtDesc(patientId).stream()
                .map(p -> mapper.toResponse(p, items.findByPrescriptionId(p.getId()))).toList();
    }
}
