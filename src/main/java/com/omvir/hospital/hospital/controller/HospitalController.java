package com.omvir.hospital.hospital.controller;

import com.omvir.hospital.hospital.dto.request.HospitalRequest;
import com.omvir.hospital.hospital.dto.response.HospitalView;
import com.omvir.hospital.hospital.service.HospitalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/hospital") @RequiredArgsConstructor
public class HospitalController {
    private final HospitalService service;
    @GetMapping public HospitalView get() { return service.get(); }
    @PutMapping @PreAuthorize("hasRole('HOSPITAL_ADMIN')")
    public HospitalView update(@Valid @RequestBody HospitalRequest request) { return service.update(request); }
}
