package com.omvir.hospital.doctor.repository;

import com.omvir.hospital.doctor.entity.DoctorProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface DoctorLockRepository extends JpaRepository<DoctorProfile, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DoctorProfile d where d.id = :id")
    Optional<DoctorProfile> lockById(@Param("id") Long id);
}
