package com.omvir.hospital.medicalrecord.repository;

import com.omvir.hospital.medicalrecord.entity.MedicalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MedicalHistoryRepository extends JpaRepository<MedicalHistory, Long> {
    List<MedicalHistory> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}
