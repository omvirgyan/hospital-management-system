package com.omvir.hospital.doctor.repository;

import com.omvir.hospital.doctor.entity.DoctorEducation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorEducationRepository extends JpaRepository<DoctorEducation, Long> {
    List<DoctorEducation> findByDoctorIdOrderByIdDesc(Long doctorId);
}
