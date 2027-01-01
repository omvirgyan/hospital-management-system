package com.omvir.hospital.doctor.repository;

import com.omvir.hospital.doctor.entity.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, Long> {
    List<DoctorAvailability> findByDoctorIdAndDayOfWeekAndActiveTrue(Long doctorId, Short dayOfWeek);
    List<DoctorAvailability> findByDoctorId(Long doctorId);
}
