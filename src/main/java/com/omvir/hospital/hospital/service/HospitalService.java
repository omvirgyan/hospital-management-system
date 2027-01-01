package com.omvir.hospital.hospital.service;

import com.omvir.hospital.hospital.mapper.HospitalMapper;
import com.omvir.hospital.audit.service.AuditService;
import com.omvir.hospital.common.ApiException;
import com.omvir.hospital.hospital.dto.request.HospitalRequest;
import com.omvir.hospital.hospital.dto.response.HospitalView;
import com.omvir.hospital.hospital.entity.Hospital;
import com.omvir.hospital.hospital.enums.HospitalStatus;
import com.omvir.hospital.hospital.repository.HospitalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service @RequiredArgsConstructor
public class HospitalService {
    private final HospitalMapper mapper;
    private final HospitalRepository hospitals;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public HospitalView get() {
        return hospitals.findFirstByOrderByIdAsc().map(mapper::toResponse)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "Hospital profile not configured"));
    }

    @Transactional
    public HospitalView update(HospitalRequest r) {
        Hospital h = hospitals.findFirstByOrderByIdAsc().orElseGet(() -> {
            Hospital created = new Hospital();
            created.setCreatedAt(LocalDateTime.now());
            created.setStatus(HospitalStatus.ACTIVE);
            return created;
        });
        mapper.update(r, h);
        h.setUpdatedAt(LocalDateTime.now());
        h = hospitals.save(h);
        audit.record("UPDATE_HOSPITAL_PROFILE", null);
        return mapper.toResponse(h);
    }


}
