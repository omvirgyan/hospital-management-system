package com.omvir.hospital.doctor.repository;

import com.omvir.hospital.doctor.entity.DoctorLeave;
import com.omvir.hospital.doctor.enums.DoctorLeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface DoctorLeaveRepository extends JpaRepository<DoctorLeave, Long> {
    boolean existsByDoctorIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndStatus(Long doctorId, LocalDate date1, LocalDate date2, DoctorLeaveStatus status);
    List<DoctorLeave> findByDoctorId(Long doctorId);
}
