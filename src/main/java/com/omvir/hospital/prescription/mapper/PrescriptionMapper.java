package com.omvir.hospital.prescription.mapper;

import com.omvir.hospital.prescription.dto.request.*;
import com.omvir.hospital.prescription.dto.response.*;
import com.omvir.hospital.prescription.entity.*;
import com.omvir.hospital.consultation.entity.Consultation;
import java.util.List;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PrescriptionMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "instructions", source = "request.instructions")
    @Mapping(target = "consultation", source = "consultation")
    @Mapping(target = "doctor", source = "consultation.doctor")
    @Mapping(target = "patient", source = "consultation.patient")
    Prescription toEntity(PrescriptionRequest request, Consultation consultation);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "medicineName", source = "request.medicineName")
    @Mapping(target = "dosage", source = "request.dosage")
    @Mapping(target = "frequency", source = "request.frequency")
    @Mapping(target = "route", source = "request.route")
    @Mapping(target = "duration", source = "request.duration")
    @Mapping(target = "quantity", source = "request.quantity")
    @Mapping(target = "instructions", source = "request.instructions")
    @Mapping(target = "prescription", source = "prescription")
    PrescriptionItem toItem(ItemRequest request, Prescription prescription);

    ItemResponse toItemResponse(PrescriptionItem item);

    @Mapping(target = "id", source = "prescription.id")
    @Mapping(target = "consultationId", source = "prescription.consultation.id")
    @Mapping(target = "patientId", source = "prescription.patient.id")
    @Mapping(target = "status", source = "prescription.status")
    @Mapping(target = "items", source = "items")
    PrescriptionView toResponse(Prescription prescription, List<PrescriptionItem> items);
}
