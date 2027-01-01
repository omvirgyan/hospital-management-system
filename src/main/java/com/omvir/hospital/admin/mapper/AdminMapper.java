package com.omvir.hospital.admin.mapper;

import com.omvir.hospital.admin.dto.request.*;
import com.omvir.hospital.admin.dto.response.*;
import com.omvir.hospital.admin.entity.*;
import com.omvir.hospital.auth.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AdminMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "email", source = "normalizedEmail")
    @Mapping(target = "password", source = "passwordHash")
    User toUser(CreateAdminRequest request, String normalizedEmail, String passwordHash);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "status", source = "request.status")
    void updateStatus(ChangeStatusRequest request, @MappingTarget User user);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "request.firstName")
    @Mapping(target = "lastName", source = "request.lastName")
    @Mapping(target = "user", source = "user")
    HospitalAdminProfile toProfile(CreateAdminRequest request, User user);

    AdminView toResponse(User user);
}
