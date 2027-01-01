package com.omvir.hospital.document.repository;

import com.omvir.hospital.document.entity.MedicalDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicalDocumentRepository extends JpaRepository<MedicalDocument, Long> {
    List<MedicalDocument> findByPatientIdOrderByUploadedAtDesc(Long patientId);
}
