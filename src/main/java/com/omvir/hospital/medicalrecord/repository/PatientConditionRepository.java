package com.omvir.hospital.medicalrecord.repository;

import com.omvir.hospital.medicalrecord.entity.PatientCondition;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PatientConditionRepository extends JpaRepository<PatientCondition, Long> {
    List<PatientCondition> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}
