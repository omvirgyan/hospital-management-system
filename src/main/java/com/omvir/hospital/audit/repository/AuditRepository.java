package com.omvir.hospital.audit.repository;
import com.omvir.hospital.audit.entity.AuditLog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;

public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findByActionContainingIgnoreCase(String action, Pageable page);
    @Query("select a from AuditLog a where (:search = '' or lower(a.action) like lower(concat('%', :search, '%'))) " +
            "and (:category = '' or lower(a.action) like lower(concat('%', :category, '%'))) " +
            "and (:fromTime is null or a.occurredAt >= :fromTime) and (:toTime is null or a.occurredAt < :toTime)")
    Page<AuditLog> search(@Param("search") String search, @Param("category") String category,
                          @Param("fromTime") Instant fromTime,
                          @Param("toTime") Instant toTime, Pageable page);
}
