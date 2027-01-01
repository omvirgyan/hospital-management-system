package com.omvir.hospital.hospital.repository;

import com.omvir.hospital.hospital.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    Optional<Hospital> findFirstByOrderByIdAsc();
}
