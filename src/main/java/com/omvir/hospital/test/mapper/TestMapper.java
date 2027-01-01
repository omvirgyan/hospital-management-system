package com.omvir.hospital.test.mapper;

import com.omvir.hospital.test.dto.request.*;
import com.omvir.hospital.test.dto.response.*;
import com.omvir.hospital.test.entity.*;
import com.omvir.hospital.consultation.entity.Consultation;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TestMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "testName", source = "request.testName")
    @Mapping(target = "reason", source = "request.reason")
    @Mapping(target = "priority", source = "request.priority")
    @Mapping(target = "consultation", source = "consultation")
    @Mapping(target = "doctor", source = "consultation.doctor")
    @Mapping(target = "patient", source = "consultation.patient")
    TestOrder toOrder(OrderRequest request, Consultation consultation);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "result", source = "request.result")
    @Mapping(target = "unit", source = "request.unit")
    @Mapping(target = "referenceRange", source = "request.referenceRange")
    @Mapping(target = "remarks", source = "request.remarks")
    @Mapping(target = "testOrder", source = "order")
    @Mapping(target = "patient", source = "order.patient")
    TestResult toResult(ResultRequest request, TestOrder order);

    @Mapping(target = "consultationId", source = "consultation.id")
    @Mapping(target = "patientId", source = "patient.id")
    OrderView toResponse(TestOrder order);

    @Mapping(target = "testOrderId", source = "testOrder.id")
    @Mapping(target = "patientId", source = "patient.id")
    ResultView toResponse(TestResult result);
}
