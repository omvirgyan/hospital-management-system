package com.omvir.hospital.appointment.mapper;

import com.omvir.hospital.appointment.dto.request.*;
import com.omvir.hospital.appointment.dto.response.*;
import com.omvir.hospital.appointment.entity.*;
import com.omvir.hospital.doctor.entity.DoctorProfile;
import com.omvir.hospital.patient.entity.PatientProfile;
import java.time.LocalTime;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AppointmentMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "startTime", source = "request.startTime")
    @Mapping(target = "reason", source = "request.reason")
    @Mapping(target = "appointmentDate", source = "request.date")
    @Mapping(target = "doctor", source = "doctor")
    @Mapping(target = "patient", source = "patient")
    @Mapping(target = "endTime", source = "endTime")
    Appointment toEntity(BookRequest request, DoctorProfile doctor, PatientProfile patient, LocalTime endTime);

    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "doctorName", expression = "java(appointment.getDoctor().getFirstName() + \" \" + appointment.getDoctor().getLastName())")
    @Mapping(target = "patientName", expression = "java(appointment.getPatient().getFirstName() + \" \" + appointment.getPatient().getLastName())")
    @Mapping(target = "date", source = "appointmentDate")
    AppointmentView toResponse(Appointment appointment);
}
