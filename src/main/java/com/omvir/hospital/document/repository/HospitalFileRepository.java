package com.omvir.hospital.document.repository;

import com.omvir.hospital.document.entity.HospitalFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HospitalFileRepository
        extends JpaRepository<HospitalFile, Long> {

    List<HospitalFile> findByOwnerIdAndOwnerTypeAndDeletedFalse(
            Long ownerId,
            com.omvir.hospital.document.enums.FileOwnerType ownerType
    );

}