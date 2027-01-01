package com.omvir.hospital.hospital.mapper;

import com.omvir.hospital.hospital.dto.request.*;
import com.omvir.hospital.hospital.dto.response.*;
import com.omvir.hospital.hospital.entity.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface HospitalMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "registrationNumber", source = "request.registrationNumber")
    @Mapping(target = "contactEmail", source = "request.contactEmail")
    @Mapping(target = "contactPhone", source = "request.contactPhone")
    @Mapping(target = "website", source = "request.website")
    @Mapping(target = "addressLine", source = "request.addressLine")
    @Mapping(target = "city", source = "request.city")
    @Mapping(target = "state", source = "request.state")
    @Mapping(target = "postalCode", source = "request.postalCode")
    @Mapping(target = "country", source = "request.country")
    void update(HospitalRequest request, @MappingTarget Hospital hospital);

    HospitalView toResponse(Hospital hospital);
}
