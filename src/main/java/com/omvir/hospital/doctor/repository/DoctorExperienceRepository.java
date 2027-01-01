package com.omvir.hospital.doctor.repository;

import com.omvir.hospital.doctor.entity.DoctorExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorExperienceRepository extends JpaRepository<DoctorExperience, Long> {
    List<DoctorExperience> findByDoctorIdOrderByIdDesc(Long doctorId);
}
