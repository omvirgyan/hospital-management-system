package com.omvir.hospital.admin.repository;

import com.omvir.hospital.admin.entity.HospitalAdminProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdminProfileRepository extends JpaRepository<HospitalAdminProfile, Long> {
    Optional<HospitalAdminProfile> findByUserId(Long userId);
}
