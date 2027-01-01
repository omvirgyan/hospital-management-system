package com.omvir.hospital.diagnosis.repository;

import com.omvir.hospital.diagnosis.entity.Diagnosis;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DiagnosisRepository extends JpaRepository<Diagnosis, Long> {
    List<Diagnosis> findByPatientIdOrderByDiagnosedAtDesc(Long patientId);
}
