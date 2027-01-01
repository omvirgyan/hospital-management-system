package com.omvir.hospital.patient.mapper;

import com.omvir.hospital.patient.dto.request.*;
import com.omvir.hospital.patient.dto.response.*;
import com.omvir.hospital.patient.entity.*;
import com.omvir.hospital.auth.dto.request.RegisterPatientRequest;
import com.omvir.hospital.auth.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PatientMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "request.firstName")
    @Mapping(target = "lastName", source = "request.lastName")
    @Mapping(target = "dateOfBirth", source = "request.dateOfBirth")
    @Mapping(target = "user", source = "user")
    PatientProfile fromRegistration(RegisterPatientRequest request, User user);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "request.firstName")
    @Mapping(target = "lastName", source = "request.lastName")
    @Mapping(target = "dateOfBirth", source = "request.dateOfBirth")
    @Mapping(target = "gender", source = "request.gender")
    @Mapping(target = "bloodGroup", source = "request.bloodGroup")
    @Mapping(target = "phone", source = "request.phone")
    @Mapping(target = "alternatePhone", source = "request.alternatePhone")
    @Mapping(target = "emailDisplay", source = "request.emailDisplay")
    @Mapping(target = "profilePhotoUrl", source = "request.profilePhotoUrl")
    @Mapping(target = "addressLine", source = "request.addressLine")
    @Mapping(target = "city", source = "request.city")
    @Mapping(target = "state", source = "request.state")
    @Mapping(target = "postalCode", source = "request.postalCode")
    @Mapping(target = "country", source = "request.country")
    @Mapping(target = "emergencyContactName", source = "request.emergencyContactName")
    @Mapping(target = "emergencyContactPhone", source = "request.emergencyContactPhone")
    @Mapping(target = "emergencyContactRelation", source = "request.emergencyContactRelation")
    void update(UpdatePatientRequest request, @MappingTarget PatientProfile patient);

    PatientView toResponse(PatientProfile patient);
}
