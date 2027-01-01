package com.omvir.hospital.medicalrecord.mapper;

import com.omvir.hospital.medicalrecord.dto.request.*;
import com.omvir.hospital.medicalrecord.dto.response.*;
import com.omvir.hospital.medicalrecord.entity.*;
import com.omvir.hospital.patient.entity.PatientProfile;
import com.omvir.hospital.auth.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PatientRecordMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "conditionName", source = "request.conditionName")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "diagnosedDate", source = "request.diagnosedDate")
    @Mapping(target = "status", source = "request.status")
    @Mapping(target = "notes", source = "request.notes")
    @Mapping(target = "patient", source = "patient")
    @Mapping(target = "recordedBy", source = "recordedBy")
    PatientCondition toEntity(ConditionRequest request, PatientProfile patient, User recordedBy);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "allergen", source = "request.allergen")
    @Mapping(target = "reaction", source = "request.reaction")
    @Mapping(target = "severity", source = "request.severity")
    @Mapping(target = "notes", source = "request.notes")
    @Mapping(target = "patient", source = "patient")
    @Mapping(target = "recordedBy", source = "recordedBy")
    PatientAllergy toEntity(AllergyRequest request, PatientProfile patient, User recordedBy);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "type", source = "request.type")
    @Mapping(target = "description", source = "request.description")
    @Mapping(target = "eventDate", source = "request.eventDate")
    @Mapping(target = "hospitalName", source = "request.hospitalName")
    @Mapping(target = "notes", source = "request.notes")
    @Mapping(target = "patient", source = "patient")
    @Mapping(target = "recordedBy", source = "recordedBy")
    MedicalHistory toEntity(HistoryRequest request, PatientProfile patient, User recordedBy);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "vaccineName", source = "request.vaccineName")
    @Mapping(target = "dose", source = "request.dose")
    @Mapping(target = "administeredDate", source = "request.administeredDate")
    @Mapping(target = "nextDueDate", source = "request.nextDueDate")
    @Mapping(target = "notes", source = "request.notes")
    @Mapping(target = "patient", source = "patient")
    @Mapping(target = "administeredBy", source = "recordedBy")
    Vaccination toEntity(VaccinationRequest request, PatientProfile patient, User recordedBy);

    ConditionView toResponse(PatientCondition entity);

    AllergyView toResponse(PatientAllergy entity);

    HistoryView toResponse(MedicalHistory entity);

    VaccinationView toResponse(Vaccination entity);
}
