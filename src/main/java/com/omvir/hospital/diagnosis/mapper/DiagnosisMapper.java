package com.omvir.hospital.diagnosis.mapper;

import com.omvir.hospital.diagnosis.dto.request.*;
import com.omvir.hospital.diagnosis.dto.response.*;
import com.omvir.hospital.diagnosis.entity.*;
import com.omvir.hospital.consultation.entity.Consultation;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DiagnosisMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "conditionName", source = "request.conditionName")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "consultation", source = "consultation")
    @Mapping(target = "doctor", source = "consultation.doctor")
    @Mapping(target = "patient", source = "consultation.patient")
    Diagnosis toEntity(DiagnosisRequest request, Consultation consultation);

    @Mapping(target = "consultationId", source = "consultation.id")
    DiagnosisView toResponse(Diagnosis diagnosis);
}
