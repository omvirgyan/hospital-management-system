package com.omvir.hospital.doctor.repository;


import com.omvir.hospital.doctor.entity.DoctorApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.omvir.hospital.doctor.enums.DoctorApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface DoctorRepository extends JpaRepository<DoctorApplication,Long> {
    Page<DoctorApplication> findByStatus(DoctorApplicationStatus status, Pageable pageable);
    @Query("select a from DoctorApplication a where (:status is null or a.status = :status) and " +
            "(:fromTime is null or a.createdAt >= :fromTime) and (:toTime is null or a.createdAt < :toTime) and " +
            "(:search = '' or lower(concat(a.firstName, ' ', a.lastName)) like lower(concat('%', :search, '%')) " +
            "or lower(a.specialization) like lower(concat('%', :search, '%')) " +
            "or lower(a.email) like lower(concat('%', :search, '%')))")
    Page<DoctorApplication> searchForAdmin(@Param("search") String search,
                                           @Param("status") DoctorApplicationStatus status,
                                           @Param("fromTime") LocalDateTime fromTime,
                                           @Param("toTime") LocalDateTime toTime, Pageable page);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);
    Optional<DoctorApplication> findByEmailIgnoreCase(String email);
}
