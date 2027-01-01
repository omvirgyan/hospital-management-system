package com.omvir.hospital.doctor.repository;

import com.omvir.hospital.doctor.entity.DoctorCertification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorCertificationRepository extends JpaRepository<DoctorCertification, Long> {
    List<DoctorCertification> findByDoctorIdOrderByIdDesc(Long doctorId);
}
