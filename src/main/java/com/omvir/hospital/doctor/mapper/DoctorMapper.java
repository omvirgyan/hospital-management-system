package com.omvir.hospital.doctor.mapper;

import com.omvir.hospital.doctor.dto.request.*;
import com.omvir.hospital.doctor.dto.response.*;
import com.omvir.hospital.doctor.entity.*;
import com.omvir.hospital.auth.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DoctorMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "request.firstName")
    @Mapping(target = "lastName", source = "request.lastName")
    @Mapping(target = "email", source = "normalizedEmail")
    @Mapping(target = "passwordHash", source = "passwordHash")
    @Mapping(target = "phone", source = "request.phone")
    @Mapping(target = "specialization", source = "request.specialization")
    @Mapping(target = "qualification", source = "request.qualification")
    @Mapping(target = "licenseNumber", source = "request.licenseNumber")
    DoctorApplication toApplication(ApplicationRequest request, String normalizedEmail, String passwordHash);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "status", source = "request.status")
    void updateStatus(DoctorStatusRequest request, @MappingTarget DoctorProfile doctor);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "email", source = "application.email")
    @Mapping(target = "password", source = "application.passwordHash")
    User toUser(DoctorApplication application);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "application.firstName")
    @Mapping(target = "lastName", source = "application.lastName")
    @Mapping(target = "phone", source = "application.phone")
    @Mapping(target = "specialization", source = "application.specialization")
    @Mapping(target = "qualification", source = "application.qualification")
    @Mapping(target = "licenseNumber", source = "application.licenseNumber")
    @Mapping(target = "user", source = "user")
    DoctorProfile toProfile(DoctorApplication application, User user);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "dayOfWeek", source = "request.dayOfWeek")
    @Mapping(target = "startTime", source = "request.startTime")
    @Mapping(target = "endTime", source = "request.endTime")
    @Mapping(target = "slotDurationMinutes", source = "request.slotDurationMinutes")
    @Mapping(target = "doctor", source = "doctor")
    DoctorAvailability toAvailability(AvailabilityRequest request, DoctorProfile doctor);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "startDate", source = "request.startDate")
    @Mapping(target = "endDate", source = "request.endDate")
    @Mapping(target = "reason", source = "request.reason")
    @Mapping(target = "doctor", source = "doctor")
    DoctorLeave toLeave(LeaveRequest request, DoctorProfile doctor);

    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "firstName", source = "request.firstName")
    @Mapping(target = "lastName", source = "request.lastName")
    @Mapping(target = "dateOfBirth", source = "request.dateOfBirth")
    @Mapping(target = "gender", source = "request.gender")
    @Mapping(target = "phone", source = "request.phone")
    @Mapping(target = "alternatePhone", source = "request.alternatePhone")
    @Mapping(target = "emailDisplay", source = "request.emailDisplay")
    @Mapping(target = "profilePhotoUrl", source = "request.profilePhotoUrl")
    @Mapping(target = "addressLine", source = "request.addressLine")
    @Mapping(target = "city", source = "request.city")
    @Mapping(target = "state", source = "request.state")
    @Mapping(target = "postalCode", source = "request.postalCode")
    @Mapping(target = "specialization", source = "request.specialization")
    @Mapping(target = "qualification", source = "request.qualification")
    @Mapping(target = "yearsOfExperience", source = "request.yearsOfExperience")
    @Mapping(target = "bio", source = "request.bio")
    @Mapping(target = "consultationFee", source = "request.consultationFee")
    void update(UpdateDoctorRequest request, @MappingTarget DoctorProfile doctor);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "rejectionReason", source = "request.reason")
    void applyRejection(RejectRequest request, @MappingTarget DoctorApplication application);

    ApplicationView toResponse(DoctorApplication application);

    DoctorView toResponse(DoctorProfile doctor);

    DoctorProfileView toProfileResponse(DoctorProfile doctor);

    AvailabilityView toResponse(DoctorAvailability availability);

    LeaveView toResponse(DoctorLeave leave);
}
