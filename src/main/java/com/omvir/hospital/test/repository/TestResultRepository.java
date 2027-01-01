package com.omvir.hospital.test.repository;

import com.omvir.hospital.test.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByPatientIdOrderByReportedAtDesc(Long patientId);
}
