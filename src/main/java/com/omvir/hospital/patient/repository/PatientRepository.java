package com.omvir.hospital.patient.repository;

import com.omvir.hospital.patient.entity.PatientProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import com.omvir.hospital.patient.enums.PatientStatus;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<PatientProfile, Long> {
    Optional<PatientProfile> findByUserId(Long userId);
    @Query("select p from PatientProfile p where (:status is null or p.status = :status) and (:search = '' or " +
            "lower(concat(p.firstName, ' ', p.lastName)) like lower(concat('%', :search, '%')) or " +
            "lower(p.patientNumber) like lower(concat('%', :search, '%'))) and " +
            "(:fromTime is null or p.createdAt >= :fromTime) and (:toTime is null or p.createdAt < :toTime)")
    Page<PatientProfile> searchDirectory(@Param("search") String search,
                                         @Param("status") PatientStatus status,
                                         @Param("fromTime") LocalDateTime fromTime,
                                         @Param("toTime") LocalDateTime toTime, Pageable page);
}
