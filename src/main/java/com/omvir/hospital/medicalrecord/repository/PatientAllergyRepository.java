package com.omvir.hospital.medicalrecord.repository;

import com.omvir.hospital.medicalrecord.entity.PatientAllergy;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PatientAllergyRepository extends JpaRepository<PatientAllergy, Long> {
    List<PatientAllergy> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}
