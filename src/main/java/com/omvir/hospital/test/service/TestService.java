package com.omvir.hospital.test.service;

import com.omvir.hospital.test.mapper.TestMapper;
import com.omvir.hospital.test.dto.request.OrderRequest;
import com.omvir.hospital.test.dto.response.OrderView;
import com.omvir.hospital.test.dto.request.ResultRequest;
import com.omvir.hospital.test.dto.response.ResultView;
import com.omvir.hospital.medicalrecord.service.ClinicalAccess;
import com.omvir.hospital.common.*;
import com.omvir.hospital.consultation.entity.Consultation;
import com.omvir.hospital.test.entity.*;
import com.omvir.hospital.test.repository.TestOrderRepository;
import com.omvir.hospital.test.repository.TestResultRepository;
import com.omvir.hospital.test.enums.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import com.omvir.hospital.medicalrecord.service.ClinicalLookup;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Transactional
public class TestService {
    private final TestMapper mapper;
    private final TestOrderRepository orders;
    private final TestResultRepository results;
    private final ClinicalAccess access;
    private final CurrentUser current;
    private final ClinicalLookup lookup;

    public OrderView order(OrderRequest r) {
        Consultation c = lookup.doctorConsultation(r.consultationId(), "CREATE_TEST_ORDER");
        TestOrder o = mapper.toOrder(r, c);
        o.setStatus(TestOrderStatus.ORDERED);
        o.setOrderedAt(LocalDateTime.now()); o.setCreatedAt(LocalDateTime.now()); o.setUpdatedAt(LocalDateTime.now()); o = orders.save(o);
        return mapper.toResponse(o);
    }

    public ResultView result(ResultRequest r) {
        TestOrder o = orders.findById(r.testOrderId()).orElseThrow(() -> lookup.notFound("Test order"));
        access.doctorWrite(o.getPatient().getId(), "CREATE_TEST_RESULT");
        if (!o.getDoctor().getUser().getId().equals(current.get().getId())) throw lookup.forbidden();
        if (o.getStatus() == TestOrderStatus.CANCELLED) throw new ApiException(HttpStatus.CONFLICT, "INVALID_STATE", "Test order cancelled");
        TestResult result = mapper.toResult(r, o);
        result.setReportedAt(LocalDateTime.now()); result.setCreatedAt(LocalDateTime.now()); result.setUpdatedAt(LocalDateTime.now());
        result = results.save(result); o.setStatus(TestOrderStatus.COMPLETED); o.setUpdatedAt(LocalDateTime.now());
        return mapper.toResponse(result);
    }

    public List<ResultView> results(Long patientId) {
        access.read(patientId, "READ_TEST_RESULTS");
        return results.findByPatientIdOrderByReportedAtDesc(patientId).stream()
                .map(mapper::toResponse).toList();
    }
}
