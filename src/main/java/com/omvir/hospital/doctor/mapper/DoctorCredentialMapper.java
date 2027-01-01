package com.omvir.hospital.doctor.mapper;

import com.omvir.hospital.doctor.dto.request.*;
import com.omvir.hospital.doctor.dto.response.*;
import com.omvir.hospital.doctor.entity.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DoctorCredentialMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "degree", source = "request.degree")
    @Mapping(target = "institution", source = "request.institution")
    @Mapping(target = "graduationYear", source = "request.graduationYear")
    @Mapping(target = "description", source = "request.description")
    DoctorEducation toEntity(EducationRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "degree", source = "request.degree")
    @Mapping(target = "institution", source = "request.institution")
    @Mapping(target = "graduationYear", source = "request.graduationYear")
    @Mapping(target = "description", source = "request.description")
    void update(EducationRequest request, @MappingTarget DoctorEducation entity);

    @Mapping(target = "doctorId", source = "doctor.id")
    EducationView toResponse(DoctorEducation entity);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "organization", source = "request.organization")
    @Mapping(target = "position", source = "request.position")
    @Mapping(target = "startDate", source = "request.startDate")
    @Mapping(target = "endDate", source = "request.endDate")
    @Mapping(target = "description", source = "request.description")
    DoctorExperience toEntity(ExperienceRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "organization", source = "request.organization")
    @Mapping(target = "position", source = "request.position")
    @Mapping(target = "startDate", source = "request.startDate")
    @Mapping(target = "endDate", source = "request.endDate")
    @Mapping(target = "description", source = "request.description")
    void update(ExperienceRequest request, @MappingTarget DoctorExperience entity);

    @Mapping(target = "doctorId", source = "doctor.id")
    ExperienceView toResponse(DoctorExperience entity);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "issuingOrganization", source = "request.issuingOrganization")
    @Mapping(target = "issueDate", source = "request.issueDate")
    @Mapping(target = "expiryDate", source = "request.expiryDate")
    @Mapping(target = "documentUrl", source = "request.documentUrl")
    DoctorCertification toEntity(CertificationRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "issuingOrganization", source = "request.issuingOrganization")
    @Mapping(target = "issueDate", source = "request.issueDate")
    @Mapping(target = "expiryDate", source = "request.expiryDate")
    @Mapping(target = "documentUrl", source = "request.documentUrl")
    void update(CertificationRequest request, @MappingTarget DoctorCertification entity);

    @Mapping(target = "doctorId", source = "doctor.id")
    CertificationView toResponse(DoctorCertification entity);
}
