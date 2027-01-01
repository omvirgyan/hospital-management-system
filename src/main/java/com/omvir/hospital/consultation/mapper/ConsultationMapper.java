package com.omvir.hospital.consultation.mapper;

import com.omvir.hospital.consultation.dto.request.*;
import com.omvir.hospital.consultation.dto.response.*;
import com.omvir.hospital.consultation.entity.*;
import com.omvir.hospital.appointment.entity.Appointment;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ConsultationMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "symptoms", source = "request.symptoms")
    @Mapping(target = "clinicalNotes", source = "request.clinicalNotes")
    @Mapping(target = "diagnosisSummary", source = "request.diagnosisSummary")
    @Mapping(target = "appointment", source = "appointment")
    @Mapping(target = "doctor", source = "appointment.doctor")
    @Mapping(target = "patient", source = "appointment.patient")
    Consultation toEntity(ConsultationRequest request, Appointment appointment);

    @Mapping(target = "appointmentId", source = "appointment.id")
    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "doctorId", source = "doctor.id")
    ConsultationView toResponse(Consultation consultation);
}
