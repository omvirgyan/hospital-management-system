package com.omvir.hospital.doctor.repository;

import com.omvir.hospital.doctor.entity.DoctorProfile;
import com.omvir.hospital.doctor.enums.DoctorStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.time.LocalDateTime;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {
    Optional<DoctorProfile> findByUserId(Long userId);
    Page<DoctorProfile> findByStatusAndSpecializationContainingIgnoreCase(DoctorStatus status, String specialization, Pageable page);
    Page<DoctorProfile> findBySpecializationContainingIgnoreCase(String specialization, Pageable page);
    @Query("select d from DoctorProfile d where (:status is null or d.status = :status) and " +
            "(:fromTime is null or d.updatedAt >= :fromTime) and (:toTime is null or d.updatedAt < :toTime) and " +
            "(:search = '' or lower(concat(d.firstName, ' ', d.lastName)) like lower(concat('%', :search, '%')) " +
            "or lower(d.specialization) like lower(concat('%', :search, '%'))) ")
    Page<DoctorProfile> searchForAdmin(@Param("search") String search, @Param("status") DoctorStatus status,
                                      @Param("fromTime") LocalDateTime fromTime, @Param("toTime") LocalDateTime toTime,
                                      Pageable page);
    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);
}
