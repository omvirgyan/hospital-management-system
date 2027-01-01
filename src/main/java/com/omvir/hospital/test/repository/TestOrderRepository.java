package com.omvir.hospital.test.repository;

import com.omvir.hospital.test.entity.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestOrderRepository extends JpaRepository<TestOrder, Long> {}
