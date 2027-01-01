package com.omvir.hospital.medicalrecord.repository;

import com.omvir.hospital.medicalrecord.entity.Vaccination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VaccinationRepository extends JpaRepository<Vaccination, Long> {
    List<Vaccination> findByPatientIdOrderByCreatedAtDesc(Long patientId);
}
