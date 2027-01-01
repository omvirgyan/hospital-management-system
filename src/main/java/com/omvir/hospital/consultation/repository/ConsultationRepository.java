package com.omvir.hospital.consultation.repository;

import com.omvir.hospital.consultation.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    boolean existsByAppointmentId(Long appointmentId);
}
