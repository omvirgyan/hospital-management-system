package com.omvir.hospital.auth.mapper;

import com.omvir.hospital.auth.dto.request.*;
import com.omvir.hospital.auth.dto.response.*;
import com.omvir.hospital.auth.entity.*;
import com.omvir.hospital.auth.enums.Role;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "email", source = "normalizedEmail")
    @Mapping(target = "password", source = "passwordHash")
    User toEntity(RegisterPatientRequest request, String normalizedEmail, String passwordHash);

    @Mapping(target = "profileId", ignore = true)
    UserResponse toResponse(User user);

    TokenResponse toTokenResponse(String accessToken, String refreshToken, long expiresInSeconds, Role role);
}
